package com.infiniteops.release.kafka;

import com.infiniteops.release.entity.Release;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReleaseEventProducer {

    private final KafkaTemplate<String, InfiniteOpsEvent> kafkaTemplate;
    private static final String TOPIC = "release-approved";

    public void sendReleaseApproved(Release release, String userId) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("userId", userId);
        metadata.put("details", "Release version " + release.getVersion() + " has been approved for " + release.getTargetEnvironment());

        InfiniteOpsEvent event = InfiniteOpsEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("RELEASE_APPROVED")
                .service("release-service")
                .releaseVersion(release.getVersion())
                .environment(release.getTargetEnvironment().name())
                .timestamp(Instant.now().toString())
                .status("APPROVED")
                .metadata(metadata)
                .build();

        log.info("PUBLISHING Kafka event. Topic: '{}', Event ID: '{}', Payload: {}", TOPIC, event.getEventId(), event);
        
        kafkaTemplate.send(TOPIC, event.getReleaseVersion(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("PUBLISH SUCCESS. Topic: '{}', Offset: {}", TOPIC, result.getRecordMetadata().offset());
                    } else {
                        log.error("PUBLISH FAILED. Topic: '{}', Error: {}", TOPIC, ex.getMessage(), ex);
                    }
                });
    }
}
