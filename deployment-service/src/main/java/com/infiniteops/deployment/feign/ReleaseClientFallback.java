package com.infiniteops.deployment.feign;

import com.infiniteops.deployment.dto.ApiResponse;
import com.infiniteops.deployment.dto.ReleaseResponse;
import com.infiniteops.deployment.dto.ReleaseStatusUpdateRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class ReleaseClientFallback implements ReleaseClient {

    @Override
    public ResponseEntity<ApiResponse<ReleaseResponse>> getById(UUID id, String token) {
        log.error("Fallback triggered for getById! release-service is currently unavailable.");
        ReleaseResponse mockRelease = ReleaseResponse.builder()
                .id(id)
                .version("v0.0.0-fallback")
                .description("Service currently unavailable, using fallback mock")
                .targetEnvironment("DEV")
                .status("FAILED")
                .build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.success("Fallback triggered: release-service down", mockRelease));
    }

    @Override
    public ResponseEntity<ApiResponse<ReleaseResponse>> updateStatus(UUID id, ReleaseStatusUpdateRequest request, String token) {
        log.error("Fallback triggered for updateStatus! release-service is currently unavailable.");
        ReleaseResponse mockRelease = ReleaseResponse.builder()
                .id(id)
                .version("v0.0.0-fallback")
                .description("Failed to sync status downstream")
                .status(request.getStatus())
                .build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.success("Fallback triggered: release-service status update failed to sync", mockRelease));
    }
}
