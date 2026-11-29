package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Data-ownership rules. Controllers say WHO may call; this class says WHICH records they may touch. */
@Component
@RequiredArgsConstructor
public class AccessService {
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final ParentRepository parents;
    private final SectionRepository sections;
    private final TimetableRepository timetables;

    public boolean has(User u, RoleName r) { return u.getRoles().stream().anyMatch(x -> x.getName() == r); }
    public boolean isAdmin(User u) { return has(u, RoleName.ADMIN) || has(u, RoleName.SUPER_ADMIN); }

    /** Sections a teacher is class-teacher of, or teaches in the timetable. */
    @Transactional(readOnly = true)
    public Set<Long> teacherSectionIds(User u) {
        Set<Long> ids = new HashSet<>();
        teachers.findByUserId(u.getId()).ifPresent(t -> {
            ids.addAll(sections.idsByClassTeacher(t.getId()));
            ids.addAll(timetables.sectionIdsByTeacher(t.getId()));
        });
        return ids;
    }

    /** The student themself, or all children of a parent. */
    @Transactional(readOnly = true)
    public List<Student> familyStudents(User u) {
        List<Student> list = new ArrayList<>();
        students.findByUserId(u.getId()).ifPresent(list::add);
        list.addAll(parents.childrenOf(u.getId()));
        return list;
    }

    @Transactional(readOnly = true)
    public void assertCanViewSection(User u, Long sectionId) {
        if (isAdmin(u)) return;
        if (has(u, RoleName.TEACHER) && teacherSectionIds(u).contains(sectionId)) return;
        if ((has(u, RoleName.STUDENT) || has(u, RoleName.PARENT))
                && familyStudents(u).stream().anyMatch(s -> s.getSection().getId().equals(sectionId))) return;
        throw ApiException.forbidden("You do not have access to this class");
    }

    @Transactional(readOnly = true)
    public void assertCanViewStudent(User u, Student s) {
        if (isAdmin(u)) return;
        if (has(u, RoleName.TEACHER) && teacherSectionIds(u).contains(s.getSection().getId())) return;
        if (has(u, RoleName.STUDENT) && s.getUser() != null && s.getUser().getId().equals(u.getId())) return;
        if (has(u, RoleName.PARENT) && parents.isParentOf(u.getId(), s.getId())) return;
        throw ApiException.forbidden("You do not have access to this student");
    }
}
