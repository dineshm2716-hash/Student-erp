package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "fee_payments") @Getter @Setter
public class FeePayment extends BaseEntity {
    @ManyToOne(optional = false) private StudentFee studentFee;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private LocalDate paidOn;
    @Column(length = 20) private String payMethod;
    @Column(nullable = false, unique = true, length = 40) private String receiptNo;
    @ManyToOne @JoinColumn(name = "received_by") private User receivedBy;
}
