package com.infiniteops.audit.controller;

import com.infiniteops.audit.dto.ApiResponse;
import com.infiniteops.audit.dto.ErrorResponse;
import com.infiniteops.audit.entity.AuditLog;
import com.infiniteops.audit.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Platform Governance Auditing Controller", description = "Endpoints for retrieving the immutable system timeline of release and deployment logs")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping("/logs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all immutable audit logs", description = "Retrieves a comprehensive governance activity timeline ordered by timestamp descending.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<AuditLog>>> getTimelineLogs() {
        log.info("REST request to fetch all audit timeline logs");
        List<AuditLog> logs = auditLogRepository.findAllByOrderByTimestampDesc();
        return ResponseEntity.ok(ApiResponse.success("Platform audit timeline logs retrieved successfully", logs));
    }
}
