package com.infiniteops.release.controller;

import com.infiniteops.release.dto.*;
import com.infiniteops.release.entity.ReleaseAuditLog;
import com.infiniteops.release.repository.ReleaseAuditLogRepository;
import com.infiniteops.release.service.ReleaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/releases")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Release Orchestration Controller", description = "Endpoints for creating, updating, submitting, approving, and auditing software releases")
public class ReleaseController {

    private final ReleaseService releaseService;
    private final ReleaseAuditLogRepository auditLogRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'DEVOPS_ENGINEER', 'ADMIN')")
    @Operation(summary = "Create a new release", description = "Creates a new release in DRAFT state. Accessible by developers and DevOps engineers.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> create(@Valid @RequestBody ReleaseRequest request, Principal principal) {
        String username = principal.getName();
        log.info("REST request to create release version {} by {}", request.getVersion(), username);
        ReleaseResponse response = releaseService.createRelease(request, username);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release created successfully", response));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all releases", description = "Retrieves all releases registered in the system ordered by creation date.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<List<ReleaseResponse>>> getAll() {
        log.info("REST request to get all releases");
        List<ReleaseResponse> releases = releaseService.getAllReleases();
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Releases retrieved successfully", releases));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a release by ID", description = "Retrieves a specific release details by UUID.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> getById(@PathVariable UUID id) {
        log.info("REST request to get release by ID: {}", id);
        ReleaseResponse response = releaseService.getReleaseById(id);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'DEVOPS_ENGINEER', 'ADMIN')")
    @Operation(summary = "Update an existing release", description = "Updates version or description if release is in DRAFT or READY state.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> update(@PathVariable UUID id, @Valid @RequestBody ReleaseRequest request) {
        log.info("REST request to update release ID: {}", id);
        ReleaseResponse response = releaseService.updateRelease(id, request);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release updated successfully", response));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'DEVOPS_ENGINEER', 'ADMIN')")
    @Operation(summary = "Submit a release for approval", description = "Transitions release from DRAFT to READY state.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> submit(@PathVariable UUID id, Principal principal) {
        String username = principal.getName();
        log.info("REST request to submit release ID {} for approval by {}", id, username);
        ReleaseResponse response = releaseService.submitRelease(id, username);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release submitted for approval successfully", response));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVOPS_ENGINEER')")
    @Operation(summary = "Approve a release version", description = "Approves a READY release and publishes the 'release-approved' Kafka event. Allowed for Admins and DevOps.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> approve(@PathVariable UUID id, Principal principal) {
        String username = principal.getName();
        log.info("REST request to approve release ID {} by {}", id, username);
        ReleaseResponse response = releaseService.approveRelease(id, username);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release approved successfully", response));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("isAuthenticated()") // Feign client will be authenticated
    @Operation(summary = "Update release status (Internal)", description = "Updates release status downstream from deployment workflows.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<ReleaseResponse>> updateStatus(@PathVariable UUID id, 
                                                                                                  @Valid @RequestBody ReleaseStatusUpdateRequest request, 
                                                                                                  Principal principal) {
        String operator = principal.getName();
        log.info("REST request to update status of release ID {} to {} by {}", id, request.getStatus(), operator);
        ReleaseResponse response = releaseService.updateReleaseStatus(id, request, operator);
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Release status updated", response));
    }

    @GetMapping("/history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Retrieve release audit logs", description = "Fetches the full timeline of release transitions and activities.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<com.infiniteops.release.dto.ApiResponse<List<ReleaseAuditLog>>> getAuditHistory() {
        log.info("REST request to get release audit log history");
        List<ReleaseAuditLog> logs = auditLogRepository.findAll();
        return ResponseEntity.ok(com.infiniteops.release.dto.ApiResponse.success("Audit history retrieved successfully", logs));
    }
}
