package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findAllByOrderByStartDateDesc();
    List<Exam> findTop5ByStartDateGreaterThanEqualOrderByStartDate(LocalDate d);
}
