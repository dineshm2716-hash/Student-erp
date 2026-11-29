package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);
    List<Attendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);
    long countByAttendanceDateAndStatus(LocalDate date, Attendance.Status status);
    long countByStudentId(Long studentId);
    long countByStudentIdAndStatusIn(Long studentId, Collection<Attendance.Status> statuses);
    @Query("select a from Attendance a where a.student.section.id = :sid and a.attendanceDate = :d")
    List<Attendance> bySectionAndDate(@Param("sid") Long sid, @Param("d") LocalDate d);
    @Query("select a from Attendance a where a.student.section.id = :sid and a.attendanceDate between :from and :to")
    List<Attendance> bySectionBetween(@Param("sid") Long sid, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
