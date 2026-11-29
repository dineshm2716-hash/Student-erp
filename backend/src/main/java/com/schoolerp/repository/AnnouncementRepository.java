package com.schoolerp.repository;

import com.schoolerp.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByPublishedTrueAndAudienceInOrderByCreatedAtDesc(Collection<Announcement.Audience> audiences);
    List<Announcement> findAllByOrderByCreatedAtDesc();
    List<Announcement> findTop5ByOrderByCreatedAtDesc();
    List<Announcement> findTop5ByPublishedTrueAndAudienceInOrderByCreatedAtDesc(Collection<Announcement.Audience> audiences);
}
