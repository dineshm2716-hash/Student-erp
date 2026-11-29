package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "teachers") @Getter @Setter
public class Teacher extends BaseEntity {
    @Column(nullable = false, unique = true, length = 30) private String employeeId;
    @Column(nullable = false) private String fullName;
    private String email;
    private String phone;
    private String qualification;
    private String subject;
    private Integer experienceYears;
    private boolean archived;
    @OneToOne @JoinColumn(name = "user_id", unique = true) private User user;
}
