package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.entity.Announcement.Audience;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository repo;
    private final AccessService access;

    AnnouncementDto dto(Announcement a) {
        return new AnnouncementDto(a.getId(), a.getTitle(), a.getBody(), a.getAudience(), a.getEventDate(), a.isPublished(),
                a.getCreatedBy() == null ? null : a.getCreatedBy().getFullName(), a.getCreatedAt());
    }

    List<Audience> audiencesFor(User u) {
        if (access.has(u, RoleName.TEACHER)) return List.of(Audience.ALL, Audience.TEACHERS);
        if (access.has(u, RoleName.PARENT)) return List.of(Audience.ALL, Audience.PARENTS);
        return List.of(Audience.ALL, Audience.STUDENTS);
    }

    /** Everyone sees published notices meant for their role; admins see everything. */
    @Transactional(readOnly = true)
    public List<AnnouncementDto> list(User u) {
        var list = access.isAdmin(u) ? repo.findAllByOrderByCreatedAtDesc() : repo.findByPublishedTrueAndAudienceInOrderByCreatedAtDesc(audiencesFor(u));
        return list.stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> recent(User u) {
        var list = access.isAdmin(u) ? repo.findTop5ByOrderByCreatedAtDesc() : repo.findTop5ByPublishedTrueAndAudienceInOrderByCreatedAtDesc(audiencesFor(u));
        return list.stream().map(this::dto).toList();
    }

    @Transactional
    public AnnouncementDto save(Long id, AnnouncementRequest r, User u) {
        Announcement a = id == null ? new Announcement() : repo.findById(id).orElseThrow(() -> ApiException.notFound("Announcement not found"));
        a.setTitle(r.title().trim()); a.setBody(r.body()); a.setAudience(r.audience()); a.setEventDate(r.eventDate()); a.setPublished(r.published());
        if (id == null) a.setCreatedBy(u);
        return dto(repo.save(a));
    }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
