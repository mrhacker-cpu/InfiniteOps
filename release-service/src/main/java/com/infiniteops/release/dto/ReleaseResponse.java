package com.infiniteops.release.dto;

import com.infiniteops.release.enums.ReleaseState;
import com.infiniteops.release.enums.TargetEnvironment;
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
public class ReleaseResponse {
    private UUID id;
    private String version;
    private String description;
    private TargetEnvironment targetEnvironment;
    private ReleaseState status;
    private String createdBy;
    private String approvedBy;
    private Instant createdAt;
    private Instant approvedAt;
}
