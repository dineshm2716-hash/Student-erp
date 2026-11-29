package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherRepository repo;
    private final SectionRepository sections;
    private final TimetableRepository timetables;

    private TeacherDto dto(Teacher t) {
        Set<Long> ids = new HashSet<>(sections.idsByClassTeacher(t.getId()));
        ids.addAll(timetables.sectionIdsByTeacher(t.getId()));
        String assigned = sections.findAllById(ids).stream().map(Section::label).sorted().collect(Collectors.joining(", "));
        return new TeacherDto(t.getId(), t.getEmployeeId(), t.getFullName(), t.getEmail(), t.getPhone(), t.getQualification(), t.getSubject(), t.getExperienceYears(), assigned);
    }

    @Transactional(readOnly = true)
    public Page<TeacherDto> list(String q, Pageable p) { return repo.search(q.trim(), p).map(this::dto); }

    @Transactional(readOnly = true)
    public List<TeacherDto> all() { return repo.findByArchivedFalseOrderByFullName().stream().map(this::dto).toList(); }

    @Transactional
    public TeacherDto save(Long id, TeacherRequest r) {
        Teacher t = id == null ? new Teacher() : repo.findById(id).orElseThrow(() -> ApiException.notFound("Teacher not found"));
        t.setEmployeeId(r.employeeId().trim());
        t.setFullName(r.fullName().trim());
        t.setEmail(r.email());
        t.setPhone(r.phone());
        t.setQualification(r.qualification());
        t.setSubject(r.subject());
        t.setExperienceYears(r.experienceYears());
        repo.save(t);
        return dto(t);
    }

    @Transactional
    public void archive(Long id) { repo.findById(id).orElseThrow(() -> ApiException.notFound("Teacher not found")).setArchived(true); }
}
