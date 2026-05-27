package com.infiniteops.deployment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseResponse {
    private UUID id;
    private String version;
    private String description;
    private String targetEnvironment;
    private String status;
    private String createdBy;
    private String approvedBy;
}
