package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "classes") @Getter @Setter
public class SchoolClass extends BaseEntity {
    @Column(nullable = false) private String name;
    @ManyToOne @JoinColumn(name = "academic_year_id") private AcademicYear academicYear;
    @ManyToMany
    @JoinTable(name = "class_subjects", joinColumns = @JoinColumn(name = "class_id"), inverseJoinColumns = @JoinColumn(name = "subject_id"))
    private Set<Subject> subjects = new HashSet<>();
}
