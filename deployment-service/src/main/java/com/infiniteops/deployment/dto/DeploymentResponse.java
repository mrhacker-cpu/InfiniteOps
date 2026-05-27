package com.infiniteops.deployment.dto;

import com.infiniteops.deployment.enums.DeploymentState;
import com.infiniteops.deployment.enums.TargetEnvironment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeploymentResponse {
    private UUID id;
    private UUID releaseId;
    private String version;
    private TargetEnvironment environment;
    private DeploymentState status;
    private String triggeredBy;
    private Instant triggeredAt;
    private Instant completedAt;
}
