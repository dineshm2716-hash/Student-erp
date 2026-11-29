package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "sections", uniqueConstraints = @UniqueConstraint(columnNames = {"class_id", "name"})) @Getter @Setter
public class Section extends BaseEntity {
    @Column(nullable = false, length = 20) private String name;
    @ManyToOne(optional = false) @JoinColumn(name = "class_id") private SchoolClass schoolClass;
    @ManyToOne @JoinColumn(name = "class_teacher_id") private Teacher classTeacher;
    public String label() { return schoolClass.getName() + " - " + name; }
}
