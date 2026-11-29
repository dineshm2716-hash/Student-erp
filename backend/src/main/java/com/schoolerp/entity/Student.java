package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "students") @Getter @Setter
public class Student extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String admissionNo;
    @Column(nullable = false) private String firstName;
    @Column(nullable = false) private String lastName;
    private LocalDate dob;
    private String gender;
    @ManyToOne(optional = false) private Section section;
    private String contact;
    private String address;
    private LocalDate admissionDate;
    private String photoUrl;
    private boolean archived;   // soft delete
    @OneToOne @JoinColumn(name = "user_id", unique = true) private User user;
    public String fullName() { return firstName + " " + lastName; }
}
