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

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class AcademicController {
    private final AcademicService svc;
    private final TeacherService teachers;
    @GetMapping("/academic-years") @PreAuthorize(Roles.STAFF) public List<YearDto> years() { return svc.years(); }
    @PostMapping("/academic-years") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public YearDto addYear(@Valid @RequestBody YearRequest r) { return svc.saveYear(null, r); }
    @PutMapping("/academic-years/{id}") @PreAuthorize(Roles.ADMIN) public YearDto editYear(@PathVariable Long id, @Valid @RequestBody YearRequest r) { return svc.saveYear(id, r); }

    @GetMapping("/subjects") @PreAuthorize(Roles.STAFF) public List<SubjectDto> subjects() { return svc.subjects(); }
    @PostMapping("/subjects") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public SubjectDto addSubject(@Valid @RequestBody SubjectRequest r) { return svc.saveSubject(null, r); }
    @PutMapping("/subjects/{id}") @PreAuthorize(Roles.ADMIN) public SubjectDto editSubject(@PathVariable Long id, @Valid @RequestBody SubjectRequest r) { return svc.saveSubject(id, r); }

    @GetMapping("/classes") @PreAuthorize(Roles.STAFF) public List<ClassDto> classes() { return svc.classes(); }
    @PostMapping("/classes") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public ClassDto addClass(@Valid @RequestBody ClassRequest r) { return svc.saveClass(null, r); }
    @PutMapping("/classes/{id}") @PreAuthorize(Roles.ADMIN) public ClassDto editClass(@PathVariable Long id, @Valid @RequestBody ClassRequest r) { return svc.saveClass(id, r); }

    @GetMapping("/sections") @PreAuthorize(Roles.STAFF) public List<SectionDto> sections(@AuthenticationPrincipal User u) { return svc.sectionsFor(u); }
    @PostMapping("/sections") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public SectionDto addSection(@Valid @RequestBody SectionRequest r) { return svc.saveSection(null, r); }
    @PutMapping("/sections/{id}") @PreAuthorize(Roles.ADMIN) public SectionDto editSection(@PathVariable Long id, @Valid @RequestBody SectionRequest r) { return svc.saveSection(id, r); }

    @GetMapping("/parents") @PreAuthorize(Roles.ADMIN) public List<ParentDto> parents() { return svc.parents(); }
    @GetMapping("/teachers/all") @PreAuthorize(Roles.STAFF) public List<TeacherDto> allTeachers() { return teachers.all(); }
}
