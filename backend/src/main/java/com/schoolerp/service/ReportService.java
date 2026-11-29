package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import com.schoolerp.util.CsvUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.YearMonth;

/** CSV exports (open directly in Excel). The BOM makes Excel read UTF-8 correctly. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {
    private static final String BOM = "﻿";
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final StudentFeeRepository fees;
    private final AttendanceService attendance;
    private final ParentRepository parents;

    public String build(String type, Long sectionId, String month, User u) {
        StringBuilder sb = new StringBuilder(BOM);
        switch (type) {
            case "students" -> {
                sb.append(CsvUtil.row("Admission No", "Name", "Class", "Section", "Gender", "DOB", "Contact", "Parent"));
                for (Student s : students.findByArchivedFalseOrderByFirstName()) {
                    var ps = parents.byStudent(s.getId());
                    sb.append(CsvUtil.row(s.getAdmissionNo(), s.fullName(), s.getSection().getSchoolClass().getName(), s.getSection().getName(),
                            s.getGender(), s.getDob(), s.getContact(), ps.isEmpty() ? "" : ps.get(0).getFullName()));
                }
            }
            case "teachers" -> {
                sb.append(CsvUtil.row("Employee ID", "Name", "Email", "Phone", "Qualification", "Subject", "Experience (yrs)"));
                for (Teacher t : teachers.findByArchivedFalseOrderByFullName())
                    sb.append(CsvUtil.row(t.getEmployeeId(), t.getFullName(), t.getEmail(), t.getPhone(), t.getQualification(), t.getSubject(), t.getExperienceYears()));
            }
            case "fees" -> {
                sb.append(CsvUtil.row("Admission No", "Student", "Category", "Amount", "Paid", "Balance", "Due date", "Status"));
                for (StudentFee f : fees.findAllByOrderByDueDateDesc())
                    sb.append(CsvUtil.row(f.getStudent().getAdmissionNo(), f.getStudent().fullName(), f.getCategory().getName(), f.getAmount(), f.getPaidAmount(),
                            f.getAmount().subtract(f.getPaidAmount()), f.getDueDate(), FeeService.status(f)));
            }
            case "attendance" -> {
                if (sectionId == null || month == null) throw ApiException.badRequest("sectionId and month (yyyy-MM) are required");
                sb.append(CsvUtil.row("Student", "Present", "Absent", "Late", "Leave", "Attendance %"));
                for (var r : attendance.monthly(sectionId, YearMonth.parse(month), u))
                    sb.append(CsvUtil.row(r.name(), r.present(), r.absent(), r.late(), r.leave(), r.percentage()));
            }
            default -> throw ApiException.notFound("Unknown report");
        }
        return sb.toString();
    }
}
