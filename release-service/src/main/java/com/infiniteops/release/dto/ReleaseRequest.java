package com.infiniteops.release.dto;

import com.infiniteops.release.enums.TargetEnvironment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ReleaseRequest {

    @NotBlank(message = "Release version is required")
    @Pattern(regexp = "^v[0-9]+\\.[0-9]+\\.[0-9]+(-[a-zA-Z0-9.]+)?$", message = "Version must follow semantic format starting with 'v', e.g. v1.4.0")
    private String version;

    @NotBlank(message = "Release description is required")
    private String description;

    @NotNull(message = "Target environment is required")
    private TargetEnvironment targetEnvironment;
}
