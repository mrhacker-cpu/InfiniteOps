package com.infiniteops.deployment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseStatusUpdateRequest {
    private String status;
    private String notes;
}
