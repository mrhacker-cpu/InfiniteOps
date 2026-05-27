package com.infiniteops.release.dto;

import com.infiniteops.release.enums.ReleaseState;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseStatusUpdateRequest {

    @NotNull(message = "Release state status is required")
    private ReleaseState status;

    private String notes;
}
