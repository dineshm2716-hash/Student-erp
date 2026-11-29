package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "parents") @Getter @Setter
public class ParentGuardian extends BaseEntity {
    @Column(nullable = false) private String fullName;
    private String phone;
    @Column(unique = true) private String email;
    @OneToOne @JoinColumn(name = "user_id", unique = true) private User user;
    @ManyToMany
    @JoinTable(name = "parent_student", joinColumns = @JoinColumn(name = "parent_id"), inverseJoinColumns = @JoinColumn(name = "student_id"))
    private Set<Student> students = new HashSet<>();
}
