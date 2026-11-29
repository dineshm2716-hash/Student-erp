package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import com.schoolerp.util.GradeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {
    private final ExamRepository exams;
    private final ExamSubjectRepository examSubjects;
    private final ExamResultRepository results;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final StudentRepository students;
    private final AccessService access;

    ExamDto dto(Exam e) {
        var subs = examSubjects.findByExamId(e.getId()).stream()
                .map(s -> new ExamSubjectDto(s.getId(), s.getSubject().getId(), s.getSubject().getName(), s.getMaxMarks(), s.getPassMarks(), s.getExamDate())).toList();
        return new ExamDto(e.getId(), e.getName(), e.getSchoolClass().getId(), e.getSchoolClass().getName(), e.getStartDate(), e.getEndDate(), e.isPublished(), subs);
    }

    @Transactional(readOnly = true)
    public List<ExamDto> list(User u) {
        List<Exam> all = exams.findAllByOrderByStartDateDesc();
        if (!(access.isAdmin(u) || access.has(u, RoleName.TEACHER))) {
            Set<Long> classIds = access.familyStudents(u).stream().map(s -> s.getSection().getSchoolClass().getId()).collect(Collectors.toSet());
            all = all.stream().filter(e -> e.isPublished() && classIds.contains(e.getSchoolClass().getId())).toList();
        }
        return all.stream().map(this::dto).toList();
    }

    @Transactional
    public ExamDto create(ExamRequest r) {
        Exam e = new Exam();
        e.setName(r.name().trim()); e.setStartDate(r.startDate()); e.setEndDate(r.endDate());
        e.setSchoolClass(classes.findById(r.classId()).orElseThrow(() -> ApiException.badRequest("Class not found")));
        exams.save(e);
        for (ExamSubjectInput i : r.subjects()) {
            if (i.passMarks().compareTo(i.maxMarks()) > 0) throw ApiException.badRequest("Pass marks cannot exceed maximum marks");
            ExamSubject es = new ExamSubject();
            es.setExam(e); es.setMaxMarks(i.maxMarks()); es.setPassMarks(i.passMarks()); es.setExamDate(i.examDate());
            es.setSubject(subjects.findById(i.subjectId()).orElseThrow(() -> ApiException.badRequest("Subject not found")));
            examSubjects.save(es);
        }
        return dto(e);
    }

    @Transactional
    public ExamDto publish(Long id) {
        Exam e = exams.findById(id).orElseThrow(() -> ApiException.notFound("Exam not found"));
        e.setPublished(true);
        return dto(e);
    }

    @Transactional(readOnly = true)
    public List<MarkRow> sheet(Long examSubjectId, Long sectionId, User u) {
        access.assertCanViewSection(u, sectionId);
        Map<Long, BigDecimal> marks = results.findByExamSubjectId(examSubjectId).stream().collect(Collectors.toMap(r -> r.getStudent().getId(), ExamResult::getMarks));
        return students.findBySectionIdAndArchivedFalseOrderByFirstName(sectionId).stream()
                .map(s -> new MarkRow(s.getId(), s.fullName(), s.getAdmissionNo(), marks.get(s.getId()))).toList();
    }

    @Transactional
    public int enter(MarksRequest r, User u) {
        ExamSubject es = examSubjects.findById(r.examSubjectId()).orElseThrow(() -> ApiException.notFound("Exam subject not found"));
        if (es.getExam().isPublished() && !access.isAdmin(u)) throw ApiException.conflict("Results are published; only an admin can change marks");
        int n = 0;
        for (MarkEntry m : r.entries()) {
            if (m.marks() == null) continue;
            Student s = students.findById(m.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
            access.assertCanViewStudent(u, s);   // a teacher can only enter marks for their own students
            if (!s.getSection().getSchoolClass().getId().equals(es.getExam().getSchoolClass().getId())) throw ApiException.badRequest(s.getAdmissionNo() + " is not in this exam's class");
            if (m.marks().signum() < 0 || m.marks().compareTo(es.getMaxMarks()) > 0) throw ApiException.badRequest("Marks must be between 0 and " + es.getMaxMarks());
            ExamResult res = results.findByExamSubjectIdAndStudentId(es.getId(), s.getId()).orElseGet(ExamResult::new);
            res.setExamSubject(es); res.setStudent(s); res.setMarks(m.marks());
            results.save(res);
            n++;
        }
        return n;
    }

    @Transactional(readOnly = true)
    public ReportCard reportCard(Long studentId, User u) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        access.assertCanViewStudent(u, s);
        boolean staff = access.isAdmin(u) || access.has(u, RoleName.TEACHER);   // students/parents only see published exams
        Map<Long, List<ExamResult>> byExam = results.findByStudentId(studentId).stream()
                .filter(r -> staff || r.getExamSubject().getExam().isPublished())
                .sorted(Comparator.comparing((ExamResult r) -> r.getExamSubject().getExam().getStartDate()).reversed())
                .collect(Collectors.groupingBy(r -> r.getExamSubject().getExam().getId(), LinkedHashMap::new, Collectors.toList()));
        List<ExamResultDto> out = new ArrayList<>();
        byExam.forEach((examId, list) -> {
            BigDecimal total = BigDecimal.ZERO, max = BigDecimal.ZERO;
            boolean passed = true;
            List<SubjectResult> subs = new ArrayList<>();
            for (ExamResult r : list) {
                ExamSubject es = r.getExamSubject();
                total = total.add(r.getMarks()); max = max.add(es.getMaxMarks());
                if (r.getMarks().compareTo(es.getPassMarks()) < 0) passed = false;
                double p = r.getMarks().multiply(BigDecimal.valueOf(100)).divide(es.getMaxMarks(), 2, RoundingMode.HALF_UP).doubleValue();
                subs.add(new SubjectResult(es.getSubject().getName(), r.getMarks(), es.getMaxMarks(), GradeUtil.grade(p)));
            }
            double pct = max.signum() == 0 ? 0 : GradeUtil.round1(total.multiply(BigDecimal.valueOf(100)).divide(max, 2, RoundingMode.HALF_UP).doubleValue());
            out.add(new ExamResultDto(examId, list.get(0).getExamSubject().getExam().getName(), subs, total, max, pct, GradeUtil.grade(pct), passed));
        });
        return new ReportCard(s.fullName(), s.getAdmissionNo(), s.getSection().label(), out);
    }
}
