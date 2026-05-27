package com.infiniteops.deployment.service;

import com.infiniteops.deployment.dto.*;
import com.infiniteops.deployment.entity.DeploymentLog;

import java.util.List;
import java.util.UUID;

/**
 * Service managing deployments, simulated execution pipelines, and the Smart Rollback Engine.
 */
public interface DeploymentService {

    /**
     * Triggers a new deployment pipeline for an approved release.
     *
     * @param request the deployment trigger specifications
     * @param username the username triggering the deployment
     * @param token the security token to forward downstream
     * @return the created deployment details
     */
    DeploymentResponse triggerDeployment(DeploymentRequest request, String username, String token);

    /**
     * Retrieves details of a specific deployment task.
     *
     * @param id the deployment UUID
     * @return the deployment details
     */
    DeploymentResponse getDeploymentById(UUID id);

    /**
     * Manually triggers a rollback process for a failed deployment.
     *
     * @param deploymentId the UUID of the failed deployment
     * @param reason the justification/incident report notes for the rollback
     * @param operator the authorized operator executing the rollback
     * @param token the security token to forward downstream
     */
    void triggerManualRollback(UUID deploymentId, String reason, String operator, String token);

    /**
     * Retrieves the comprehensive terminal execution logs for a deployment task.
     *
     * @param deploymentId the deployment UUID
     * @return list of chronological logs representing the pipeline execution
     */
    List<DeploymentLog> getLogsForDeployment(UUID deploymentId);
}
