package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "subjects") @Getter @Setter
public class Subject extends BaseEntity {
    @Column(nullable = false) private String name;
    @Column(nullable = false, unique = true, length = 20) private String code;
}
