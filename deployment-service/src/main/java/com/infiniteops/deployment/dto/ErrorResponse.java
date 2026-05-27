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
public class ErrorResponse {
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String traceId;

    public static ErrorResponse of(int status, String error, String message, String path) {
        String currentTraceId = MDC.get("traceId");
        if (currentTraceId == null || currentTraceId.isEmpty()) {
            currentTraceId = UUID.randomUUID().toString();
        }
        return ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .traceId(currentTraceId)
                .build();
    }
}
