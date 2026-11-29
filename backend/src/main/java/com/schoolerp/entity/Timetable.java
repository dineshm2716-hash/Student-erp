package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "timetables", uniqueConstraints = @UniqueConstraint(columnNames = {"section_id", "day_of_week", "period_no"})) @Getter @Setter
public class Timetable extends BaseEntity {
    @ManyToOne(optional = false) private Section section;
    @Column(nullable = false) private int dayOfWeek;   // 1 = Monday ... 7 = Sunday
    @Column(nullable = false) private int periodNo;
    private LocalTime startTime;
    private LocalTime endTime;
    @ManyToOne private Subject subject;
    @ManyToOne private Teacher teacher;
}
