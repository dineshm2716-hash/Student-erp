package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

/** Dashboards return plain maps: easy for charts, and each role only gets its own slice of data. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final SectionRepository sections;
    private final AttendanceRepository attendance;
    private final AttendanceService attendanceService;
    private final StudentFeeRepository fees;
    private final FeePaymentRepository payments;
    private final ExamRepository exams;
    private final TimetableService timetable;
    private final AnnouncementService announcements;
    private final AccessService access;

    private List<Map<String, Object>> upcoming(Set<Long> classIds) {
        return exams.findTop5ByStartDateGreaterThanEqualOrderByStartDate(LocalDate.now().minusDays(1)).stream()
                .filter(e -> classIds == null || classIds.contains(e.getSchoolClass().getId()))
                .map(e -> Map.<String, Object>of("id", e.getId(), "name", e.getName(), "className", e.getSchoolClass().getName(), "startDate", e.getStartDate().toString())).toList();
    }

    public Map<String, Object> admin(User u) {
        LocalDate today = LocalDate.now();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("students", students.countByArchivedFalse());
        m.put("teachers", teachers.countByArchivedFalse());
        m.put("classes", classes.count());
        m.put("parents", parents.count());
        Map<String, Long> t = new LinkedHashMap<>();
        for (Attendance.Status s : Attendance.Status.values()) t.put(s.name().toLowerCase(), attendance.countByAttendanceDateAndStatus(today, s));
        m.put("todayAttendance", t);
        m.put("pendingFees", fees.totalPending());
        m.put("upcomingExams", upcoming(null));
        m.put("announcements", announcements.recent(u));
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            trend.add(Map.of("day", d.format(DateTimeFormatter.ofPattern("dd MMM")),
                    "present", attendance.countByAttendanceDateAndStatus(d, Attendance.Status.PRESENT) + attendance.countByAttendanceDateAndStatus(d, Attendance.Status.LATE),
                    "absent", attendance.countByAttendanceDateAndStatus(d, Attendance.Status.ABSENT)));
        }
        m.put("attendanceTrend", trend);
        List<Map<String, Object>> coll = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            coll.add(Map.of("month", ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), "amount", payments.sumBetween(ym.atDay(1), ym.atEndOfMonth())));
        }
        m.put("feeCollection", coll);
        return m;
    }

    public Map<String, Object> teacher(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        List<Map<String, Object>> secs = new ArrayList<>();
        for (Section s : sections.findAllById(access.teacherSectionIds(u)))
            secs.add(Map.of("id", s.getId(), "label", s.label(), "students", students.countBySectionIdAndArchivedFalse(s.getId())));
        m.put("sections", secs);
        m.put("todaySchedule", timetable.todayForTeacher(u, LocalDate.now().getDayOfWeek().getValue()));
        m.put("upcomingExams", upcoming(null));
        m.put("announcements", announcements.recent(u));
        return m;
    }

    private Map<String, Object> summary(Student s) {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("studentId", s.getId());
        c.put("name", s.fullName());
        c.put("sectionId", s.getSection().getId());
        c.put("sectionName", s.getSection().label());
        c.put("attendancePct", attendanceService.percentage(s.getId()));
        c.put("feeBalance", fees.balanceOf(s.getId()));
        return c;
    }

    public Map<String, Object> student(User u) {
        Student s = students.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("No student record is linked to this account"));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("summary", summary(s));
        m.put("todaySchedule", timetable.todayForSection(s.getSection().getId(), LocalDate.now().getDayOfWeek().getValue()));
        m.put("upcomingExams", upcoming(Set.of(s.getSection().getSchoolClass().getId())));
        m.put("announcements", announcements.recent(u));
        return m;
    }

    public Map<String, Object> parent(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("children", parents.childrenOf(u.getId()).stream().map(this::summary).toList());
        m.put("announcements", announcements.recent(u));
        return m;
    }
}
