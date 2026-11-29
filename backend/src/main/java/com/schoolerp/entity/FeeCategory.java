package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "fee_categories") @Getter @Setter
public class FeeCategory extends BaseEntity {
    @Column(nullable = false, unique = true) private String name;
    private String description;
    @Column(precision = 10, scale = 2) private BigDecimal defaultAmount = BigDecimal.ZERO;
}
