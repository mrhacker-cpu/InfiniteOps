package com.infiniteops.deployment.service;

import com.infiniteops.deployment.dto.*;
import com.infiniteops.deployment.entity.Deployment;
import com.infiniteops.deployment.entity.DeploymentLog;
import com.infiniteops.deployment.entity.RollbackHistory;
import com.infiniteops.deployment.enums.DeploymentState;
import com.infiniteops.deployment.enums.TargetEnvironment;
import com.infiniteops.deployment.exception.ResourceNotFoundException;
import com.infiniteops.deployment.exception.ValidationException;
import com.infiniteops.deployment.feign.ReleaseClient;
import com.infiniteops.deployment.kafka.DeploymentEventProducer;
import com.infiniteops.deployment.mapper.DeploymentMapper;
import com.infiniteops.deployment.repository.DeploymentLogRepository;
import com.infiniteops.deployment.repository.DeploymentRepository;
import com.infiniteops.deployment.repository.RollbackHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeploymentServiceImpl implements DeploymentService {

    private final DeploymentRepository deploymentRepository;
    private final DeploymentLogRepository logRepository;
    private final RollbackHistoryRepository rollbackRepository;
    private final ReleaseClient releaseClient;
    private final DeploymentMapper deploymentMapper;
    private final DeploymentEventProducer eventProducer;

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    @Value("${simulation.failure-rate:0.3}")
    private double failureRate;

    @Value("${simulation.duration-sec:2}")
    private int stepDurationSec;

    @Override
    @Transactional
    public DeploymentResponse triggerDeployment(DeploymentRequest request, String username, String token) {
        log.info("Triggering deployment process for release ID: {} by user: {}", request.getReleaseId(), username);

        // Fetch Release details via Feign to validate
        ResponseEntity<ApiResponse<ReleaseResponse>> releaseResponse = releaseClient.getById(request.getReleaseId(), token);
        if (!releaseResponse.getStatusCode().is2xxSuccessful() || releaseResponse.getBody() == null) {
            throw new ResourceNotFoundException("Could not retrieve release details from release-service");
        }

        ReleaseResponse release = releaseResponse.getBody().getData();
        if (release == null) {
            throw new ResourceNotFoundException("Release details not found");
        }

        if (!"APPROVED".equals(release.getStatus())) {
            throw new ValidationException("Only APPROVED releases can be deployed! Current release state: " + release.getStatus());
        }

        TargetEnvironment env = TargetEnvironment.valueOf(release.getTargetEnvironment());

        // Create Deployment record
        Deployment deployment = Deployment.builder()
                .releaseId(release.getId())
                .version(release.getVersion())
                .environment(env)
                .status(DeploymentState.PENDING)
                .triggeredBy(username)
                .triggeredAt(Instant.now())
                .build();

        Deployment saved = deploymentRepository.save(deployment);

        // Add initial log
        writeLog(saved.getId(), "Deployment Initialized", "SUCCESS", "Deployment pipeline scheduled for release " + release.getVersion());

        // Async execution of the pipeline
        executorService.submit(() -> runPipelineSimulation(saved, token));

        return deploymentMapper.toResponse(saved);
    }

    @Override
    public DeploymentResponse getDeploymentById(UUID id) {
        log.info("Fetching deployment by ID: {}", id);
        Deployment deployment = deploymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deployment not found with ID: " + id));
        return deploymentMapper.toResponse(deployment);
    }

    @Override
    @Transactional
    public void triggerManualRollback(UUID deploymentId, String reason, String operator, String token) {
        log.info("Manual rollback triggered for failed deployment ID: {} by operator: {}", deploymentId, operator);
        Deployment failedDeployment = deploymentRepository.findById(deploymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Deployment not found with ID: " + deploymentId));

        if (failedDeployment.getStatus() != DeploymentState.FAILED) {
            throw new ValidationException("Manual rollback can only be triggered for FAILED deployments");
        }

        executorService.submit(() -> executeRollback(failedDeployment, token, "Manual roll back triggered by " + operator + ": " + reason));
    }

    @Override
    public List<DeploymentLog> getLogsForDeployment(UUID deploymentId) {
        log.info("Retrieving execution logs for deployment ID: {}", deploymentId);
        return logRepository.findAllByDeploymentIdOrderByTimestampAsc(deploymentId);
    }

    private void runPipelineSimulation(Deployment deployment, String token) {
        UUID depId = deployment.getId();
        String version = deployment.getVersion();
        String env = deployment.getEnvironment().name();
        log.info("Asynchronously running pipeline simulation for Deployment ID: {}, Version: {}, Environment: {}", depId, version, env);

        try {
            // Update state: RUNNING
            deployment.setStatus(DeploymentState.RUNNING);
            deploymentRepository.save(deployment);

            // Publish started event to Kafka
            eventProducer.publishEvent("deployment-started", "DEPLOYMENT_STARTED", version, env, "RUNNING", 
                    Map.of("deploymentId", depId.toString(), "triggeredBy", deployment.getTriggeredBy()));

            String[] stages = {
                    "Environment Pre-check",
                    "Artifact Acquisition",
                    "Configuration Mapping",
                    "Service Provisioning",
                    "Health Probe validation"
            };

            boolean hasFailed = false;
            String failureMessage = "";

            for (int i = 0; i < stages.length; i++) {
                String stage = stages[i];
                writeLog(depId, stage, "RUNNING", "Started executing stage: " + stage);
                
                // Sleep for simulated duration
                Thread.sleep(stepDurationSec * 1000L);

                // Simulation: Fail at 'Service Provisioning' or 'Health Probe' with random probability
                if (i >= 3 && Math.random() < failureRate) {
                    hasFailed = true;
                    failureMessage = "Failed at stage: " + stage + " due to simulated runtime exception. Connection timed out or server unavailable.";
                    writeLog(depId, stage, "FAILED", failureMessage);
                    break;
                }

                writeLog(depId, stage, "SUCCESS", "Completed stage: " + stage + " successfully.");
            }

            if (hasFailed) {
                log.warn("Deployment ID {} FAILED in environment {}", depId, env);
                deployment.setStatus(DeploymentState.FAILED);
                deployment.setCompletedAt(Instant.now());
                deploymentRepository.save(deployment);

                // Publish failed event
                eventProducer.publishEvent("deployment-failed", "DEPLOYMENT_FAILED", version, env, "FAILED", 
                        Map.of("deploymentId", depId.toString(), "failureReason", failureMessage));

                // AUTO-TRIGGER THE SMART ROLLBACK ENGINE!
                writeLog(depId, "Smart Rollback Engine", "RUNNING", "Deployment failed. Auto-triggering Smart Rollback Engine to find stable release.");
                executeRollback(deployment, token, "Auto rollback triggered by failure: " + failureMessage);

            } else {
                log.info("Deployment ID {} SUCCESSFUL in environment {}", depId, env);
                deployment.setStatus(DeploymentState.SUCCESS);
                deployment.setCompletedAt(Instant.now());
                deploymentRepository.save(deployment);

                // Publish success event
                eventProducer.publishEvent("deployment-success", "DEPLOYMENT_SUCCESS", version, env, "SUCCESS", 
                        Map.of("deploymentId", depId.toString()));

                // Update Release state in release-service via Feign to DEPLOYED
                releaseClient.updateStatus(deployment.getReleaseId(), new ReleaseStatusUpdateRequest("DEPLOYED", "Successfully deployed to " + env), token);
                writeLog(depId, "Pipeline Complete", "SUCCESS", "Deployment pipeline executed and release status set to DEPLOYED downstream.");
            }

        } catch (Exception e) {
            log.error("Error executing simulated pipeline: {}", e.getMessage(), e);
            writeLog(depId, "Runtime Pipeline Error", "FAILED", "Pipeline aborted: " + e.getMessage());
            deployment.setStatus(DeploymentState.FAILED);
            deployment.setCompletedAt(Instant.now());
            deploymentRepository.save(deployment);
        }
    }

    private void executeRollback(Deployment failedDeployment, String token, String reason) {
        UUID depId = failedDeployment.getId();
        TargetEnvironment env = failedDeployment.getEnvironment();
        log.info("Executing Smart Rollback Engine for failed deployment ID: {} in environment: {}", depId, env);

        // 1. Search for last successful deployment in this environment
        Optional<Deployment> stableDeploymentOpt = deploymentRepository
                .findFirstByEnvironmentAndStatusOrderByCompletedAtDesc(env, DeploymentState.SUCCESS);

        if (stableDeploymentOpt.isPresent()) {
            Deployment stableDeployment = stableDeploymentOpt.get();
            String restoredVersion = stableDeployment.getVersion();
            log.info("Last stable deployment version found: {} for environment {}", restoredVersion, env);

            writeLog(depId, "Smart Rollback Engine", "RUNNING", "Last stable version identified: " + restoredVersion + ". Initiating rollback process...");

            try {
                // Sleep for simulated rollback action
                Thread.sleep(stepDurationSec * 1000L);

                // Save rollback incident log
                RollbackHistory rollback = RollbackHistory.builder()
                        .deploymentId(depId)
                        .failedVersion(failedDeployment.getVersion())
                        .restoredVersion(restoredVersion)
                        .triggerReason(reason)
                        .triggeredAt(Instant.now())
                        .build();
                rollbackRepository.save(rollback);

                // Publish rollback-triggered event to Kafka
                Map<String, Object> incidentMetadata = new HashMap<>();
                incidentMetadata.put("failedDeploymentId", depId.toString());
                incidentMetadata.put("restoredDeploymentId", stableDeployment.getId().toString());
                incidentMetadata.put("incidentReason", reason);
                incidentMetadata.put("restoredVersion", restoredVersion);

                eventProducer.publishEvent("rollback-triggered", "ROLLBACK_TRIGGERED", failedDeployment.getVersion(), env.name(), "ROLLED_BACK", incidentMetadata);

                // Update current deployment state to ROLLED_BACK
                failedDeployment.setStatus(DeploymentState.ROLLED_BACK);
                deploymentRepository.save(failedDeployment);

                // Update Release state in release-service via Feign to ROLLED_BACK
                releaseClient.updateStatus(failedDeployment.getReleaseId(), new ReleaseStatusUpdateRequest("ROLLED_BACK", "Deployment failed. Automated rollback restored version: " + restoredVersion), token);

                writeLog(depId, "Smart Rollback Engine", "SUCCESS", "Rollback complete. Restored version " + restoredVersion + " as active in environment " + env);
                log.info("Rollback successfully completed for deployment ID: {}. Restored version: {}", depId, restoredVersion);

            } catch (Exception e) {
                log.error("Rollback process failed: {}", e.getMessage(), e);
                writeLog(depId, "Smart Rollback Engine", "FAILED", "Rollback execution failed: " + e.getMessage());
            }

        } else {
            log.warn("No successful previous deployment found for environment {}. Cannot perform auto-rollback.", env);
            writeLog(depId, "Smart Rollback Engine", "FAILED", "No previous successful deployment found in environment " + env + ". Auto-rollback is aborted.");
            
            // Just update release state to FAILED
            try {
                releaseClient.updateStatus(failedDeployment.getReleaseId(), new ReleaseStatusUpdateRequest("FAILED", "Deployment failed. No stable release found to rollback to."), token);
            } catch (Exception fe) {
                log.error("Failed to update release status to FAILED downstream: {}", fe.getMessage());
            }
        }
    }

    private void writeLog(UUID deploymentId, String stageName, String status, String message) {
        DeploymentLog logEntry = DeploymentLog.builder()
                .deploymentId(deploymentId)
                .stageName(stageName)
                .status(status)
                .logMessage(message)
                .timestamp(Instant.now())
                .build();
        logRepository.save(logEntry);
        log.info("[Pipeline Log - {}] Stage: '{}', Status: '{}' - {}", deploymentId, stageName, status, message);
    }
}
