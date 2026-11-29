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

@RestController @RequestMapping("/api/attendance") @RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService svc;
    /** Roll-call sheet for one section on one date. */
    @GetMapping @PreAuthorize(Roles.STAFF)
    public List<AttendanceRow> day(@RequestParam Long sectionId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @AuthenticationPrincipal User u) { return svc.day(sectionId, date, u); }
    @PostMapping @PreAuthorize(Roles.STAFF)
    public Map<String, Integer> mark(@Valid @RequestBody AttendanceRequest r, @AuthenticationPrincipal User u) { return Map.of("saved", svc.mark(r, u)); }
    @GetMapping("/student/{studentId}")
    public AttendanceSummary student(@PathVariable Long studentId, @AuthenticationPrincipal User u) { return svc.summary(studentId, u); }
    /** Monthly class report. The id here is the SECTION id (a section is the actual roll-call group). */
    @GetMapping("/class/{sectionId}") @PreAuthorize(Roles.STAFF)
    public List<AttendanceReportRow> clazz(@PathVariable Long sectionId, @RequestParam String month, @AuthenticationPrincipal User u) { return svc.monthly(sectionId, java.time.YearMonth.parse(month), u); }
}
