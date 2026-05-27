package com.infiniteops.notification.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfiniteOpsEvent {
    private String eventId;
    private String eventType;
    private String service;
    private String releaseVersion;
    private String environment;
    private String timestamp;
    private String status;
    private Map<String, Object> metadata;
}
