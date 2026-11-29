package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySectionIdOrderByDayOfWeekAscPeriodNoAsc(Long sectionId);
    List<Timetable> findByTeacherIdOrderByDayOfWeekAscPeriodNoAsc(Long teacherId);
    List<Timetable> findBySectionIdAndDayOfWeekOrderByPeriodNo(Long sectionId, int day);
    List<Timetable> findByTeacherIdAndDayOfWeekOrderByPeriodNo(Long teacherId, int day);
    Optional<Timetable> findBySectionIdAndDayOfWeekAndPeriodNo(Long sectionId, int day, int period);
    @Query("select distinct t.section.id from Timetable t where t.teacher.id = :tid")
    List<Long> sectionIdsByTeacher(@Param("tid") Long tid);
}
