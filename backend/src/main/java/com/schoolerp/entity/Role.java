package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "roles") @Getter @Setter
public class Role extends BaseEntity {
    @Enumerated(EnumType.STRING) @Column(nullable = false, unique = true, length = 30)
    private RoleName name;
}
