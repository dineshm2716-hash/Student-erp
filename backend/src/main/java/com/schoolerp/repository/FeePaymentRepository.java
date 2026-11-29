package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    List<FeePayment> findByStudentFeeIdOrderByPaidOnDesc(Long feeId);
    @Query("select coalesce(sum(p.amount),0) from FeePayment p where p.paidOn between :a and :b")
    BigDecimal sumBetween(@Param("a") LocalDate a, @Param("b") LocalDate b);
}
