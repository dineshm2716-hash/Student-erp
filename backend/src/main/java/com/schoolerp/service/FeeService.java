package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class FeeService {
    private final StudentFeeRepository fees;
    private final FeePaymentRepository payments;
    private final FeeCategoryRepository categories;
    private final StudentRepository students;
    private final AccessService access;

    static String status(StudentFee f) {
        if (f.getPaidAmount().compareTo(f.getAmount()) >= 0) return "PAID";
        return f.getPaidAmount().signum() > 0 ? "PARTIAL" : "PENDING";
    }

    FeeDto dto(StudentFee f) {
        Student s = f.getStudent();
        List<PaymentDto> ps = payments.findByStudentFeeIdOrderByPaidOnDesc(f.getId()).stream()
                .map(p -> new PaymentDto(p.getId(), p.getReceiptNo(), p.getAmount(), p.getPaidOn(), p.getPayMethod())).toList();
        return new FeeDto(f.getId(), s.getId(), s.fullName(), s.getAdmissionNo(), f.getCategory().getName(), f.getAmount(), f.getPaidAmount(),
                f.getAmount().subtract(f.getPaidAmount()), f.getDueDate(), status(f), ps);
    }

    // ---- categories ----
    private FeeCategoryDto dto(FeeCategory c) { return new FeeCategoryDto(c.getId(), c.getName(), c.getDescription(), c.getDefaultAmount()); }
    @Transactional(readOnly = true)
    public List<FeeCategoryDto> categories() { return categories.findAll(Sort.by("name")).stream().map(this::dto).toList(); }
    @Transactional
    public FeeCategoryDto saveCategory(Long id, FeeCategoryRequest r) {
        FeeCategory c = id == null ? new FeeCategory() : categories.findById(id).orElseThrow(() -> ApiException.notFound("Fee category not found"));
        c.setName(r.name().trim()); c.setDescription(r.description()); c.setDefaultAmount(r.defaultAmount());
        return dto(categories.save(c));
    }

    @Transactional(readOnly = true)
    public Page<FeeDto> list(String status, Pageable p) { return fees.list(status.toUpperCase(), p).map(this::dto); }

    @Transactional(readOnly = true)
    public List<FeeDto> forStudent(Long studentId, User u) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        access.assertCanViewStudent(u, s);
        return fees.findByStudentIdOrderByDueDateDesc(studentId).stream().map(this::dto).toList();
    }

    /** Assign one category to one student or to every student of a section. */
    @Transactional
    public int assign(FeeAssignRequest r) {
        FeeCategory c = categories.findById(r.categoryId()).orElseThrow(() -> ApiException.badRequest("Fee category not found"));
        BigDecimal amount = r.amount() != null ? r.amount() : c.getDefaultAmount();
        if (amount.signum() <= 0) throw ApiException.badRequest("Amount must be greater than zero");
        List<Student> targets = r.studentId() != null
                ? List.of(students.findById(r.studentId()).orElseThrow(() -> ApiException.notFound("Student not found")))
                : r.sectionId() != null ? students.findBySectionIdAndArchivedFalseOrderByFirstName(r.sectionId()) : List.of();
        if (targets.isEmpty()) throw ApiException.badRequest("Choose a student or a section that has students");
        for (Student s : targets) {
            StudentFee f = new StudentFee();
            f.setStudent(s); f.setCategory(c); f.setAmount(amount); f.setDueDate(r.dueDate());
            fees.save(f);
        }
        return targets.size();
    }

    @Transactional
    public ReceiptDto pay(PaymentRequest r, User u) {
        StudentFee f = fees.findById(r.studentFeeId()).orElseThrow(() -> ApiException.notFound("Fee not found"));
        BigDecimal balance = f.getAmount().subtract(f.getPaidAmount());
        if (r.amount().compareTo(balance) > 0) throw ApiException.badRequest("Payment is more than the balance of " + balance);
        FeePayment p = new FeePayment();
        p.setStudentFee(f); p.setAmount(r.amount()); p.setPayMethod(r.method()); p.setPaidOn(LocalDate.now()); p.setReceivedBy(u);
        p.setReceiptNo("RCP-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + ThreadLocalRandom.current().nextInt(100000, 999999));
        f.setPaidAmount(f.getPaidAmount().add(r.amount()));
        payments.save(p);
        return receipt(p);
    }

    @Transactional(readOnly = true)
    public ReceiptDto receipt(Long paymentId, User u) {
        FeePayment p = payments.findById(paymentId).orElseThrow(() -> ApiException.notFound("Receipt not found"));
        access.assertCanViewStudent(u, p.getStudentFee().getStudent());
        return receipt(p);
    }

    private ReceiptDto receipt(FeePayment p) {
        StudentFee f = p.getStudentFee();
        Student s = f.getStudent();
        return new ReceiptDto(p.getId(), p.getReceiptNo(), s.fullName(), s.getAdmissionNo(), s.getSection().label(), f.getCategory().getName(),
                p.getAmount(), p.getPaidOn(), p.getPayMethod(), f.getAmount().subtract(f.getPaidAmount()),
                p.getReceivedBy() == null ? null : p.getReceivedBy().getFullName());
    }
}
