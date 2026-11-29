package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "exam_results", uniqueConstraints = @UniqueConstraint(columnNames = {"exam_subject_id", "student_id"})) @Getter @Setter
public class ExamResult extends BaseEntity {
    @ManyToOne(optional = false) private ExamSubject examSubject;
    @ManyToOne(optional = false) private Student student;
    @Column(precision = 6, scale = 2) private BigDecimal marks;
}
