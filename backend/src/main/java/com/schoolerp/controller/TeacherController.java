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

@RestController @RequestMapping("/api/teachers") @RequiredArgsConstructor @PreAuthorize(Roles.ADMIN)
public class TeacherController {
    private final TeacherService svc;
    @GetMapping public Page<TeacherDto> list(@RequestParam(defaultValue = "") String q, @PageableDefault(size = 10, sort = "fullName") Pageable p) { return svc.list(q, p); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public TeacherDto create(@Valid @RequestBody TeacherRequest r) { return svc.save(null, r); }
    @PutMapping("/{id}") public TeacherDto update(@PathVariable Long id, @Valid @RequestBody TeacherRequest r) { return svc.save(id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void archive(@PathVariable Long id) { svc.archive(id); }
}
