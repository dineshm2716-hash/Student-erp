package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "student_attendance", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "attendance_date"})) @Getter @Setter
public class Attendance extends BaseEntity {
    public enum Status { PRESENT, ABSENT, LATE, LEAVE }
    @ManyToOne(optional = false) private Student student;
    @Column(nullable = false) private LocalDate attendanceDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Status status;
    @ManyToOne @JoinColumn(name = "marked_by") private User markedBy;
}
