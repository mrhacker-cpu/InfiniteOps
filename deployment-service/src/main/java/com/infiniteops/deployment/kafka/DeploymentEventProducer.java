package com.infiniteops.deployment.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeploymentEventProducer {

    private final KafkaTemplate<String, InfiniteOpsEvent> kafkaTemplate;

    public void publishEvent(String topic, String eventType, String version, String environment, String status, Map<String, Object> metadata) {
        InfiniteOpsEvent event = InfiniteOpsEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .service("deployment-service")
                .releaseVersion(version)
                .environment(environment)
                .timestamp(Instant.now().toString())
                .status(status)
                .metadata(metadata)
                .build();

        log.info("PUBLISHING Kafka event. Topic: '{}', Event ID: '{}', Payload: {}", topic, event.getEventId(), event);

        kafkaTemplate.send(topic, event.getReleaseVersion(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("PUBLISH SUCCESS. Topic: '{}', Offset: {}", topic, result.getRecordMetadata().offset());
                    } else {
                        log.error("PUBLISH FAILED. Topic: '{}', Error: {}", topic, ex.getMessage(), ex);
                    }
                });
    }
}
