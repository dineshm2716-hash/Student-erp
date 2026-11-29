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

@RestController @RequestMapping("/api/timetable") @RequiredArgsConstructor
public class TimetableController {
    private final TimetableService svc;
    @GetMapping("/section/{sectionId}") public List<TimetableDto> section(@PathVariable Long sectionId, @AuthenticationPrincipal User u) { return svc.forSection(sectionId, u); }
    @GetMapping("/me") @PreAuthorize("hasRole('TEACHER')") public List<TimetableDto> mine(@AuthenticationPrincipal User u) { return svc.forTeacher(u); }
    @PostMapping @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public TimetableDto save(@Valid @RequestBody TimetableRequest r) { return svc.save(r); }
    @DeleteMapping("/{id}") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { svc.delete(id); }
}
