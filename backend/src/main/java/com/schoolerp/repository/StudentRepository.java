package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    boolean existsByAdmissionNo(String admissionNo);
    long countByArchivedFalse();
    long countBySectionIdAndArchivedFalse(Long sectionId);
    List<Student> findBySectionIdAndArchivedFalseOrderByFirstName(Long sectionId);
    List<Student> findByArchivedFalseOrderByFirstName();
    @Query("select s from Student s where s.archived = false "
         + "and (:classId = 0 or s.section.schoolClass.id = :classId) and (:sectionId = 0 or s.section.id = :sectionId) "
         + "and (:all = true or s.section.id in :ids) "
         + "and (lower(concat(s.firstName, ' ', s.lastName)) like lower(concat('%', :q, '%')) or lower(s.admissionNo) like lower(concat('%', :q, '%')))")
    Page<Student> search(@Param("q") String q, @Param("classId") long classId, @Param("sectionId") long sectionId,
                         @Param("all") boolean all, @Param("ids") Collection<Long> ids, Pageable pageable);
}
