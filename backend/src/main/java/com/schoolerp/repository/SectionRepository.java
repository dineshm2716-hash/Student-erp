package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findBySchoolClassId(Long classId);
    @Query("select s.id from Section s where s.classTeacher.id = :tid")
    List<Long> idsByClassTeacher(@Param("tid") Long tid);
}
