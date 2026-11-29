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

@RestController @RequestMapping("/api/reports") @RequiredArgsConstructor @PreAuthorize(Roles.ADMIN)
public class ReportController {
    private final ReportService svc;
    @GetMapping("/{type}")
    public ResponseEntity<byte[]> csv(@PathVariable String type, @RequestParam(required = false) Long sectionId, @RequestParam(required = false) String month, @AuthenticationPrincipal User u) {
        byte[] body = svc.build(type, sectionId, month, u).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(type + "-report.csv").build().toString()).body(body);
    }
}
