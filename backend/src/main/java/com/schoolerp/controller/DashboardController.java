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

@RestController @RequestMapping("/api/dashboard") @RequiredArgsConstructor
public class DashboardController {
    private final DashboardService svc;
    @GetMapping("/admin") @PreAuthorize(Roles.ADMIN) public Map<String, Object> admin(@AuthenticationPrincipal User u) { return svc.admin(u); }
    @GetMapping("/teacher") @PreAuthorize("hasRole('TEACHER')") public Map<String, Object> teacher(@AuthenticationPrincipal User u) { return svc.teacher(u); }
    @GetMapping("/student") @PreAuthorize("hasRole('STUDENT')") public Map<String, Object> student(@AuthenticationPrincipal User u) { return svc.student(u); }
    @GetMapping("/parent") @PreAuthorize("hasRole('PARENT')") public Map<String, Object> parent(@AuthenticationPrincipal User u) { return svc.parent(u); }
}
