package com.infiniteops.deployment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rollback_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RollbackHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "deployment_id", nullable = false)
    private UUID deploymentId;

    @Column(name = "failed_version", nullable = false, length = 50)
    private String failedVersion;

    @Column(name = "restored_version", nullable = false, length = 50)
    private String restoredVersion;

    @Column(name = "trigger_reason", nullable = false, length = 1000)
    private String triggerReason;

    @Column(name = "triggered_at", nullable = false)
    private Instant triggeredAt;
}
