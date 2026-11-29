package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    List<StudentFee> findByStudentIdOrderByDueDateDesc(Long studentId);
    @Query("select f from StudentFee f where (:status = 'ALL' or (:status = 'PAID' and f.paidAmount >= f.amount) or (:status = 'PENDING' and f.paidAmount < f.amount))")
    Page<StudentFee> list(@Param("status") String status, Pageable pageable);
    @Query("select coalesce(sum(f.amount - f.paidAmount),0) from StudentFee f")
    BigDecimal totalPending();
    @Query("select coalesce(sum(f.amount - f.paidAmount),0) from StudentFee f where f.student.id = :sid")
    BigDecimal balanceOf(@Param("sid") Long sid);
    List<StudentFee> findAllByOrderByDueDateDesc();
}
