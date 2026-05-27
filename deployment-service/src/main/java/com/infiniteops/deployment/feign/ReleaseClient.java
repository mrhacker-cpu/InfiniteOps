package com.infiniteops.deployment.feign;

import com.infiniteops.deployment.dto.ApiResponse;
import com.infiniteops.deployment.dto.ReleaseResponse;
import com.infiniteops.deployment.dto.ReleaseStatusUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "release-service", fallback = ReleaseClientFallback.class)
public interface ReleaseClient {

    @GetMapping("/releases/{id}")
    ResponseEntity<ApiResponse<ReleaseResponse>> getById(@PathVariable("id") UUID id, 
                                                         @RequestHeader("Authorization") String token);

    @PutMapping("/releases/{id}/status")
    ResponseEntity<ApiResponse<ReleaseResponse>> updateStatus(@PathVariable("id") UUID id, 
                                                              @RequestBody ReleaseStatusUpdateRequest request, 
                                                              @RequestHeader("Authorization") String token);
}
