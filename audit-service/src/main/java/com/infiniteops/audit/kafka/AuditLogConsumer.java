package com.infiniteops.audit.kafka;

import com.infiniteops.audit.entity.AuditLog;
import com.infiniteops.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogConsumer {

    private final AuditLogRepository auditLogRepository;

    @KafkaListener(topics = {
            "release-approved",
            "deployment-started",
            "deployment-success",
            "deployment-failed",
            "rollback-triggered"
    }, groupId = "audit-group")
    public void consumeOrchestrationEvent(InfiniteOpsEvent event) {
        log.info("AUDITING Kafka event. Event ID: '{}', Service: '{}', Type: '{}', Version: '{}', Env: '{}'",
                event.getEventId(), event.getService(), event.getEventType(), event.getReleaseVersion(), event.getEnvironment());

        String details = "State transition to: " + event.getStatus();
        String failureReason = null;
        String restoredVersion = null;

        if (event.getMetadata() != null) {
            details = (String) event.getMetadata().getOrDefault("details", details);
            failureReason = (String) event.getMetadata().get("failureReason");
            restoredVersion = (String) event.getMetadata().get("restoredVersion");
        }

        AuditLog auditLog = AuditLog.builder()
                .id(UUID.randomUUID())
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .service(event.getService())
                .releaseVersion(event.getReleaseVersion())
                .environment(event.getEnvironment())
                .timestamp(Instant.parse(event.getTimestamp()))
                .status(event.getStatus())
                .details(details)
                .failureReason(failureReason)
                .restoredVersion(restoredVersion)
                .build();

        AuditLog saved = auditLogRepository.save(auditLog);
        log.info("Audit log recorded with timeline entry ID: {}", saved.getId());
    }
}
