package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUserId(Long userId);
    long countByArchivedFalse();
    @Query("select t from Teacher t where t.archived = false and (lower(t.fullName) like lower(concat('%', :q, '%')) or lower(t.employeeId) like lower(concat('%', :q, '%')))")
    Page<Teacher> search(@Param("q") String q, Pageable pageable);
    List<Teacher> findByArchivedFalseOrderByFullName();
}
