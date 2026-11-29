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

@RestController @RequestMapping("/api/fees") @RequiredArgsConstructor
public class FeeController {
    private final FeeService svc;
    @GetMapping @PreAuthorize(Roles.ADMIN)
    public Page<FeeDto> list(@RequestParam(defaultValue = "ALL") String status, @PageableDefault(size = 10, sort = "dueDate", direction = Sort.Direction.DESC) Pageable p) { return svc.list(status, p); }
    @PostMapping @PreAuthorize(Roles.ADMIN)
    public Map<String, Integer> assign(@Valid @RequestBody FeeAssignRequest r) { return Map.of("created", svc.assign(r)); }
    @GetMapping("/categories") @PreAuthorize(Roles.ADMIN) public List<FeeCategoryDto> categories() { return svc.categories(); }
    @PostMapping("/categories") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED) public FeeCategoryDto addCategory(@Valid @RequestBody FeeCategoryRequest r) { return svc.saveCategory(null, r); }
    @PutMapping("/categories/{id}") @PreAuthorize(Roles.ADMIN) public FeeCategoryDto editCategory(@PathVariable Long id, @Valid @RequestBody FeeCategoryRequest r) { return svc.saveCategory(id, r); }
    @PostMapping("/payments") @PreAuthorize(Roles.ADMIN) @ResponseStatus(HttpStatus.CREATED)
    public ReceiptDto pay(@Valid @RequestBody PaymentRequest r, @AuthenticationPrincipal User u) { return svc.pay(r, u); }
    @GetMapping("/student/{studentId}") public List<FeeDto> student(@PathVariable Long studentId, @AuthenticationPrincipal User u) { return svc.forStudent(studentId, u); }
    @GetMapping("/payments/{id}/receipt") public ReceiptDto receipt(@PathVariable Long id, @AuthenticationPrincipal User u) { return svc.receipt(id, u); }
}
