package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/** Academic years, subjects, classes and sections. */
@Service
@RequiredArgsConstructor
@Transactional
public class AcademicService {
    private final AcademicYearRepository years;
    private final SubjectRepository subjects;
    private final SchoolClassRepository classes;
    private final SectionRepository sections;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    private final AccessService access;

    // ---- academic years ----
    private YearDto dto(AcademicYear y) { return new YearDto(y.getId(), y.getName(), y.getStartDate(), y.getEndDate(), y.isCurrentYear()); }
    @Transactional(readOnly = true)
    public List<YearDto> years() { return years.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream().map(this::dto).toList(); }
    public YearDto saveYear(Long id, YearRequest r) {
        AcademicYear y = id == null ? new AcademicYear() : years.findById(id).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        if (r.currentYear()) years.findAll().forEach(o -> o.setCurrentYear(false));   // only one current year
        y.setName(r.name().trim()); y.setStartDate(r.startDate()); y.setEndDate(r.endDate()); y.setCurrentYear(r.currentYear());
        return dto(years.save(y));
    }

    // ---- subjects ----
    private SubjectDto dto(Subject s) { return new SubjectDto(s.getId(), s.getName(), s.getCode()); }
    @Transactional(readOnly = true)
    public List<SubjectDto> subjects() { return subjects.findAll(Sort.by("name")).stream().map(this::dto).toList(); }
    public SubjectDto saveSubject(Long id, SubjectRequest r) {
        Subject s = id == null ? new Subject() : subjects.findById(id).orElseThrow(() -> ApiException.notFound("Subject not found"));
        s.setName(r.name().trim()); s.setCode(r.code().trim().toUpperCase());
        return dto(subjects.save(s));
    }

    // ---- classes ----
    private ClassDto dto(SchoolClass c) {
        return new ClassDto(c.getId(), c.getName(), c.getAcademicYear() == null ? null : c.getAcademicYear().getId(),
                c.getAcademicYear() == null ? null : c.getAcademicYear().getName(),
                c.getSubjects().stream().map(Subject::getId).toList(),
                c.getSubjects().stream().map(Subject::getName).sorted().collect(Collectors.joining(", ")));
    }
    @Transactional(readOnly = true)
    public List<ClassDto> classes() { return classes.findAll(Sort.by("name")).stream().map(this::dto).toList(); }
    public ClassDto saveClass(Long id, ClassRequest r) {
        SchoolClass c = id == null ? new SchoolClass() : classes.findById(id).orElseThrow(() -> ApiException.notFound("Class not found"));
        c.setName(r.name().trim());
        c.setAcademicYear(r.academicYearId() == null ? null : years.findById(r.academicYearId()).orElseThrow(() -> ApiException.badRequest("Academic year not found")));
        c.setSubjects(r.subjectIds() == null ? new HashSet<>() : new HashSet<>(subjects.findAllById(r.subjectIds())));
        return dto(classes.save(c));
    }

    // ---- sections ----
    private SectionDto dto(Section s) {
        Teacher t = s.getClassTeacher();
        return new SectionDto(s.getId(), s.getName(), s.getSchoolClass().getId(), s.getSchoolClass().getName(),
                t == null ? null : t.getId(), t == null ? null : t.getFullName(), s.label());
    }
    /** Admin: every section. Teacher: only the sections they teach. */
    @Transactional(readOnly = true)
    public List<SectionDto> sectionsFor(User u) {
        List<Section> list = access.isAdmin(u) ? sections.findAll() : sections.findAllById(access.teacherSectionIds(u));
        return list.stream().sorted(Comparator.comparing(Section::label)).map(this::dto).toList();
    }
    public SectionDto saveSection(Long id, SectionRequest r) {
        Section s = id == null ? new Section() : sections.findById(id).orElseThrow(() -> ApiException.notFound("Section not found"));
        s.setName(r.name().trim());
        s.setSchoolClass(classes.findById(r.classId()).orElseThrow(() -> ApiException.badRequest("Class not found")));
        s.setClassTeacher(r.classTeacherId() == null ? null : teachers.findById(r.classTeacherId()).orElseThrow(() -> ApiException.badRequest("Teacher not found")));
        return dto(sections.save(s));
    }

    // ---- parents (read-only list used by the "create user" screen) ----
    @Transactional(readOnly = true)
    public List<ParentDto> parents() { return parents.findAll().stream().map(p -> new ParentDto(p.getId(), p.getFullName(), p.getPhone(), p.getEmail())).toList(); }
}
