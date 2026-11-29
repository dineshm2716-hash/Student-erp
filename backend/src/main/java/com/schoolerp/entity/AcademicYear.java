package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "academic_years") @Getter @Setter
public class AcademicYear extends BaseEntity {
    @Column(nullable = false, unique = true, length = 20) private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentYear;
}
