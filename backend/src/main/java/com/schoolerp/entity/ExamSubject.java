package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "exam_subjects", uniqueConstraints = @UniqueConstraint(columnNames = {"exam_id", "subject_id"})) @Getter @Setter
public class ExamSubject extends BaseEntity {
    @ManyToOne(optional = false) private Exam exam;
    @ManyToOne(optional = false) private Subject subject;
    @Column(precision = 6, scale = 2) private BigDecimal maxMarks;
    @Column(precision = 6, scale = 2) private BigDecimal passMarks;
    private LocalDate examDate;
}
