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

@RestController @RequestMapping("/api/exams") @RequiredArgsConstructor
public class ExamController {
    private final ExamService svc;
    @GetMapping public List<ExamDto> list(@AuthenticationPrincipal User u) { return svc.list(u); }
    @PostMapping @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public ExamDto create(@Valid @RequestBody ExamRequest r) { return svc.create(r); }
    @PostMapping("/{id}/publish") @PreAuthorize(Roles.ADMIN) public ExamDto publish(@PathVariable Long id) { return svc.publish(id); }
    @GetMapping("/marks") @PreAuthorize(Roles.STAFF)
    public List<MarkRow> sheet(@RequestParam Long examSubjectId, @RequestParam Long sectionId, @AuthenticationPrincipal User u) { return svc.sheet(examSubjectId, sectionId, u); }
    @PostMapping("/results") @PreAuthorize(Roles.STAFF)
    public Map<String, Integer> enter(@Valid @RequestBody MarksRequest r, @AuthenticationPrincipal User u) { return Map.of("saved", svc.enter(r, u)); }
    @GetMapping("/results/student/{studentId}") public ReportCard results(@PathVariable Long studentId, @AuthenticationPrincipal User u) { return svc.reportCard(studentId, u); }
}
