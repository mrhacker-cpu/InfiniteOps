package com.infiniteops.deployment.controller;

import com.infiniteops.deployment.dto.ApiResponse;
import com.infiniteops.deployment.dto.DeploymentRequest;
import com.infiniteops.deployment.dto.DeploymentResponse;
import com.infiniteops.deployment.dto.ErrorResponse;
import com.infiniteops.deployment.entity.Deployment;
import com.infiniteops.deployment.entity.DeploymentLog;
import com.infiniteops.deployment.entity.RollbackHistory;
import com.infiniteops.deployment.repository.DeploymentRepository;
import com.infiniteops.deployment.repository.RollbackHistoryRepository;
import com.infiniteops.deployment.service.DeploymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/deployments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Deployment Orchestrator Controller", description = "Endpoints for initiating deployments, manual rollbacks, and reviewing execution logs and rollback history")
public class DeploymentController {

    private final DeploymentService deploymentService;
    private final DeploymentRepository deploymentRepository;
    private final RollbackHistoryRepository rollbackRepository;

    @PostMapping("/start")
    @PreAuthorize("hasAnyRole('DEVOPS_ENGINEER', 'ADMIN')")
    @Operation(summary = "Start simulated release deployment", description = "Launches an async deployment pipeline for an approved release version. DevOps/Admin only.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<DeploymentResponse>> trigger(@Valid @RequestBody DeploymentRequest request, 
                                                                    @RequestHeader(HttpHeaders.AUTHORIZATION) String token, 
                                                                    Principal principal) {
        String username = principal.getName();
        log.info("REST request to trigger deployment for release ID {} by {}", request.getReleaseId(), username);
        DeploymentResponse response = deploymentService.triggerDeployment(request, username, token);
        return ResponseEntity.ok(ApiResponse.success("Deployment pipeline successfully initialized in background", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get deployment status details", description = "Retrieves state, timestamps, and versions for a deployment UUID.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<DeploymentResponse>> getById(@PathVariable UUID id) {
        log.info("REST request to get deployment by ID: {}", id);
        DeploymentResponse response = deploymentService.getDeploymentById(id);
        return ResponseEntity.ok(ApiResponse.success("Deployment details retrieved successfully", response));
    }

    @PostMapping("/{id}/rollback")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVOPS_ENGINEER')")
    @Operation(summary = "Manually trigger rollback remediation", description = "Instructs the Smart Rollback Engine to find the last stable release and roll back. Admin/DevOps only.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<String>> manualRollback(@PathVariable UUID id, 
                                                              @RequestParam("reason") String reason, 
                                                              @RequestHeader(HttpHeaders.AUTHORIZATION) String token, 
                                                              Principal principal) {
        String operator = principal.getName();
        log.info("REST request to manually roll back deployment {} by operator {} - reason: {}", id, operator, reason);
        deploymentService.triggerManualRollback(id, reason, operator, token);
        return ResponseEntity.ok(ApiResponse.success("Manual rollback trigger submitted and executing in background", "Submitted"));
    }

    @GetMapping("/{id}/logs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Fetch pipeline execution logs", description = "Retrieves chronological log stages and terminal logs for a deployment pipeline.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<DeploymentLog>>> getLogs(@PathVariable UUID id) {
        log.info("REST request to get logs for deployment ID: {}", id);
        List<DeploymentLog> logs = deploymentService.getLogsForDeployment(id);
        return ResponseEntity.ok(ApiResponse.success("Execution logs retrieved successfully", logs));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all deployments", description = "Retrieves all deployment activities in the system ordered by trigger time.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<Deployment>>> getAll() {
        log.info("REST request to list all deployments");
        List<Deployment> deployments = deploymentRepository.findAllByOrderByTriggeredAtDesc();
        return ResponseEntity.ok(ApiResponse.success("Deployments list retrieved successfully", deployments));
    }

    @GetMapping("/rollbacks")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List rollback incidents history", description = "Fetches a log of all active rollback incidents managed by the platform.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<RollbackHistory>>> getRollbackHistory() {
        log.info("REST request to get all rollback incident histories");
        List<RollbackHistory> histories = rollbackRepository.findAllByOrderByTriggeredAtDesc();
        return ResponseEntity.ok(ApiResponse.success("Rollback histories retrieved successfully", histories));
    }
}
