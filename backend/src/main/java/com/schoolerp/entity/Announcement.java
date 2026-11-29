package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "announcements") @Getter @Setter
public class Announcement extends BaseEntity {
    public enum Audience { ALL, STUDENTS, TEACHERS, PARENTS }
    @Column(nullable = false) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String body;
    @Enumerated(EnumType.STRING) @Column(length = 12) private Audience audience = Audience.ALL;
    private LocalDate eventDate;
    private boolean published = true;
    @ManyToOne @JoinColumn(name = "created_by") private User createdBy;
}
