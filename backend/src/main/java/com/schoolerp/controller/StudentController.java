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

@RestController @RequestMapping("/api/students") @RequiredArgsConstructor
public class StudentController {
    private final StudentService svc;
    @GetMapping @PreAuthorize(Roles.STAFF)
    public Page<StudentDto> list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") long classId,
                                 @RequestParam(defaultValue = "0") long sectionId, @PageableDefault(size = 10, sort = "firstName") Pageable p, @AuthenticationPrincipal User u) {
        return svc.list(q, classId, sectionId, p, u);
    }
    @GetMapping("/{id}")   // ownership is checked inside the service
    public StudentDto get(@PathVariable Long id, @AuthenticationPrincipal User u) { return svc.get(id, u); }
    @PostMapping @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED)
    public StudentDto create(@Valid @RequestBody StudentRequest r) { return svc.create(r); }
    @PutMapping("/{id}") @PreAuthorize(Roles.ADMIN)
    public StudentDto update(@PathVariable Long id, @Valid @RequestBody StudentRequest r) { return svc.update(id, r); }
    @DeleteMapping("/{id}") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable Long id) { svc.archive(id); }
}
