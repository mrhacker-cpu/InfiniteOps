package com.infiniteops.deployment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeploymentRequest {
    @NotNull(message = "Release ID is required")
    private UUID releaseId;
}
