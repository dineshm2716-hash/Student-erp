package com.schoolerp.controller;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.User;
import com.schoolerp.service.*;
import com.schoolerp.util.Roles;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController @RequestMapping("/api/announcements") @RequiredArgsConstructor
public class AnnouncementController {
    private final AnnouncementService svc;
    @GetMapping public List<AnnouncementDto> list(@AuthenticationPrincipal User u) { return svc.list(u); }
    @PostMapping @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public AnnouncementDto create(@Valid @RequestBody AnnouncementRequest r, @AuthenticationPrincipal User u) { return svc.save(null, r, u); }
    @PutMapping("/{id}") @PreAuthorize(Roles.ADMIN) public AnnouncementDto update(@PathVariable Long id, @Valid @RequestBody AnnouncementRequest r, @AuthenticationPrincipal User u) { return svc.save(id, r, u); }
    @DeleteMapping("/{id}") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { svc.delete(id); }
}
