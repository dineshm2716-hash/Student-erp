package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimetableService {
    private final TimetableRepository repo;
    private final SectionRepository sections;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final AccessService access;

    TimetableDto dto(Timetable t) {
        return new TimetableDto(t.getId(), t.getSection().getId(), t.getSection().label(), t.getDayOfWeek(), t.getPeriodNo(), t.getStartTime(), t.getEndTime(),
                t.getSubject() == null ? null : t.getSubject().getName(), t.getTeacher() == null ? null : t.getTeacher().getFullName());
    }

    @Transactional(readOnly = true)
    public List<TimetableDto> forSection(Long sectionId, User u) {
        access.assertCanViewSection(u, sectionId);
        return repo.findBySectionIdOrderByDayOfWeekAscPeriodNoAsc(sectionId).stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public List<TimetableDto> forTeacher(User u) {
        Teacher t = teachers.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("No teacher record linked to this account"));
        return repo.findByTeacherIdOrderByDayOfWeekAscPeriodNoAsc(t.getId()).stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public List<TimetableDto> todayForSection(Long sectionId, int day) { return repo.findBySectionIdAndDayOfWeekOrderByPeriodNo(sectionId, day).stream().map(this::dto).toList(); }

    @Transactional(readOnly = true)
    public List<TimetableDto> todayForTeacher(User u, int day) {
        return teachers.findByUserId(u.getId()).map(t -> repo.findByTeacherIdAndDayOfWeekOrderByPeriodNo(t.getId(), day).stream().map(this::dto).toList()).orElse(List.of());
    }

    /** Replaces the slot if (section, day, period) is already filled. */
    @Transactional
    public TimetableDto save(TimetableRequest r) {
        if (!r.endTime().isAfter(r.startTime())) throw ApiException.badRequest("End time must be after start time");
        Timetable t = repo.findBySectionIdAndDayOfWeekAndPeriodNo(r.sectionId(), r.dayOfWeek(), r.periodNo()).orElseGet(Timetable::new);
        t.setSection(sections.findById(r.sectionId()).orElseThrow(() -> ApiException.badRequest("Section not found")));
        t.setDayOfWeek(r.dayOfWeek()); t.setPeriodNo(r.periodNo()); t.setStartTime(r.startTime()); t.setEndTime(r.endTime());
        t.setSubject(subjects.findById(r.subjectId()).orElseThrow(() -> ApiException.badRequest("Subject not found")));
        t.setTeacher(teachers.findById(r.teacherId()).orElseThrow(() -> ApiException.badRequest("Teacher not found")));
        return dto(repo.save(t));
    }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
