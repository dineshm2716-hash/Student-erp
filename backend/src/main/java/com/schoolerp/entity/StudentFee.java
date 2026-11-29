package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "student_fees") @Getter @Setter
public class StudentFee extends BaseEntity {
    @ManyToOne(optional = false) private Student student;
    @ManyToOne(optional = false) private FeeCategory category;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal amount;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal paidAmount = BigDecimal.ZERO;
    private LocalDate dueDate;
}
