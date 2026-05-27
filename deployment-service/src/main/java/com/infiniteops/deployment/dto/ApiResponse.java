package com.infiniteops.deployment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String timestamp;
    private int status;
    private String message;
    private T data;
    private String traceId;

    public static <T> ApiResponse<T> success(String message, T data) {
        String currentTraceId = MDC.get("traceId");
        if (currentTraceId == null || currentTraceId.isEmpty()) {
            currentTraceId = UUID.randomUUID().toString();
        }
        return ApiResponse.<T>builder()
                .timestamp(Instant.now().toString())
                .status(200)
                .message(message)
                .data(data)
                .traceId(currentTraceId)
                .build();
    }
}
