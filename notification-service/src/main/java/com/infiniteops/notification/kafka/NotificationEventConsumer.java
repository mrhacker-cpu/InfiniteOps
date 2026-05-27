package com.infiniteops.notification.kafka;

import com.infiniteops.notification.entity.Notification;
import com.infiniteops.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = {
            "release-approved",
            "deployment-started",
            "deployment-success",
            "deployment-failed",
            "rollback-triggered"
    }, groupId = "notification-group")
    public void consumeOrchestrationEvent(InfiniteOpsEvent event) {
        log.info("CONSUMING Kafka event. Topic Event ID: '{}', Type: '{}', Version: '{}', Environment: '{}', Status: '{}', Metadata: {}",
                event.getEventId(), event.getEventType(), event.getReleaseVersion(), event.getEnvironment(), event.getStatus(), event.getMetadata());

        String type = event.getEventType();
        String title = "";
        String message = "";

        switch (type) {
            case "RELEASE_APPROVED":
                title = "Release Approved: " + event.getReleaseVersion();
                message = "The software release version " + event.getReleaseVersion() + 
                          " has been approved by Admin/DevOps and is now ready for deployment in " + event.getEnvironment() + ".";
                break;
            case "DEPLOYMENT_STARTED":
                title = "Deployment Triggered: " + event.getReleaseVersion();
                message = "Deployment pipeline has successfully started for version " + event.getReleaseVersion() + 
                          " in environment " + event.getEnvironment() + ". Triggered by: " + event.getMetadata().getOrDefault("triggeredBy", "System");
                break;
            case "DEPLOYMENT_SUCCESS":
                title = "Deployment Successful: " + event.getReleaseVersion();
                message = "Hooray! Version " + event.getReleaseVersion() + 
                          " has been successfully deployed and verified in environment " + event.getEnvironment() + ".";
                break;
            case "DEPLOYMENT_FAILED":
                title = "Deployment Failed: " + event.getReleaseVersion();
                message = "Alert! The deployment of version " + event.getReleaseVersion() + 
                          " failed in environment " + event.getEnvironment() + "! Reason: " + event.getMetadata().getOrDefault("failureReason", "Unspecified runtime exception");
                break;
            case "ROLLBACK_TRIGGERED":
                title = "Smart Rollback Active: Restoring stable version!";
                message = "CRITICAL: The deployment of version " + event.getReleaseVersion() + " failed in " + event.getEnvironment() + 
                          ". Smart Rollback Engine has auto-triggered and successfully restored stable version: " + event.getMetadata().getOrDefault("restoredVersion", "unknown") + ".";
                break;
            default:
                title = "Orchestration Alert: " + event.getEventType();
                message = "An orchestration state change occurred for release " + event.getReleaseVersion() + " with status: " + event.getStatus();
                break;
        }

        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .type(type)
                .title(title)
                .message(message)
                .read(false)
                .timestamp(Instant.now())
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Alert Notification recorded in database with ID: {}", saved.getId());
    }
}
