package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "examinations") @Getter @Setter
public class Exam extends BaseEntity {
    @Column(nullable = false) private String name;
    @ManyToOne(optional = false) @JoinColumn(name = "class_id") private SchoolClass schoolClass;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean published;
}
