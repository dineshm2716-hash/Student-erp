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

@RestController @RequestMapping("/api/users") @RequiredArgsConstructor @PreAuthorize(Roles.ADMIN)
public class UserController {
    private final UserService svc;
    @GetMapping public Page<UserDto> list(@PageableDefault(size = 10, sort = "fullName") Pageable p) { return svc.list(p); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@Valid @RequestBody UserRequest r, @AuthenticationPrincipal User u) { return svc.create(r, u); }
    @PatchMapping("/{id}/status")
    public UserDto status(@PathVariable Long id, @RequestBody StatusRequest r, @AuthenticationPrincipal User u) { return svc.setEnabled(id, r.enabled(), u); }
}
