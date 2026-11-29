package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import com.schoolerp.util.GradeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepository repo;
    private final StudentRepository students;
    private final AccessService access;

    @Transactional(readOnly = true)
    public List<AttendanceRow> day(Long sectionId, LocalDate date, User u) {
        access.assertCanViewSection(u, sectionId);
        Map<Long, Attendance.Status> existing = repo.bySectionAndDate(sectionId, date).stream()
                .collect(Collectors.toMap(a -> a.getStudent().getId(), Attendance::getStatus));
        return students.findBySectionIdAndArchivedFalseOrderByFirstName(sectionId).stream()
                .map(s -> new AttendanceRow(s.getId(), s.fullName(), s.getAdmissionNo(), existing.get(s.getId()))).toList();
    }

    /** Upsert: marking the same student + date twice updates the row (the DB also has a unique constraint). */
    @Transactional
    public int mark(AttendanceRequest r, User u) {
        if (r.date().isAfter(LocalDate.now())) throw ApiException.badRequest("Cannot mark attendance for a future date");
        access.assertCanViewSection(u, r.sectionId());
        for (AttendanceEntry e : r.entries()) {
            Student s = students.findById(e.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
            if (!s.getSection().getId().equals(r.sectionId())) throw ApiException.badRequest(s.getAdmissionNo() + " is not in this section");
            Attendance a = repo.findByStudentIdAndAttendanceDate(s.getId(), r.date()).orElseGet(Attendance::new);
            a.setStudent(s); a.setAttendanceDate(r.date()); a.setStatus(e.status()); a.setMarkedBy(u);
            repo.save(a);
        }
        return r.entries().size();
    }

    @Transactional(readOnly = true)
    public AttendanceSummary summary(Long studentId, User u) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        access.assertCanViewStudent(u, s);
        List<Attendance> all = repo.findByStudentIdOrderByAttendanceDateDesc(studentId);
        long p = count(all, Attendance.Status.PRESENT), a = count(all, Attendance.Status.ABSENT), l = count(all, Attendance.Status.LATE), lv = count(all, Attendance.Status.LEAVE);
        long total = all.size();
        return new AttendanceSummary(p, a, l, lv, total, pct(p + l, total),
                all.stream().limit(90).map(x -> new AttendanceRecord(x.getAttendanceDate(), x.getStatus())).toList());
    }

    /** Percentage of days attended (present + late) out of all marked days. */
    @Transactional(readOnly = true)
    public double percentage(Long studentId) {
        long total = repo.countByStudentId(studentId);
        return pct(repo.countByStudentIdAndStatusIn(studentId, List.of(Attendance.Status.PRESENT, Attendance.Status.LATE)), total);
    }

    @Transactional(readOnly = true)
    public List<AttendanceReportRow> monthly(Long sectionId, YearMonth ym, User u) {
        access.assertCanViewSection(u, sectionId);
        Map<Long, List<Attendance>> byStudent = repo.bySectionBetween(sectionId, ym.atDay(1), ym.atEndOfMonth()).stream()
                .collect(Collectors.groupingBy(a -> a.getStudent().getId()));
        return students.findBySectionIdAndArchivedFalseOrderByFirstName(sectionId).stream().map(s -> {
            List<Attendance> l = byStudent.getOrDefault(s.getId(), List.of());
            long p = count(l, Attendance.Status.PRESENT), late = count(l, Attendance.Status.LATE);
            return new AttendanceReportRow(s.getId(), s.fullName(), p, count(l, Attendance.Status.ABSENT), late, count(l, Attendance.Status.LEAVE), pct(p + late, l.size()));
        }).toList();
    }

    private static long count(List<Attendance> l, Attendance.Status s) { return l.stream().filter(a -> a.getStatus() == s).count(); }
    private static double pct(long part, long total) { return total == 0 ? 0 : GradeUtil.round1(part * 100.0 / total); }
}
