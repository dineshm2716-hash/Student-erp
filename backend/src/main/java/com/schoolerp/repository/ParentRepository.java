package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface ParentRepository extends JpaRepository<ParentGuardian, Long> {
    Optional<ParentGuardian> findByUserId(Long userId);
    Optional<ParentGuardian> findByEmail(String email);
    @Query("select count(s) > 0 from ParentGuardian p join p.students s where p.user.id = :uid and s.id = :sid")
    boolean isParentOf(@Param("uid") Long uid, @Param("sid") Long sid);
    @Query("select s from ParentGuardian p join p.students s where p.user.id = :uid")
    List<Student> childrenOf(@Param("uid") Long uid);
    @Query("select p from ParentGuardian p join p.students s where s.id = :sid")
    List<ParentGuardian> byStudent(@Param("sid") Long sid);
}
