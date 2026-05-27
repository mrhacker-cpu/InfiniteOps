package com.infiniteops.audit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "event_id", nullable = false, length = 100)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, length = 100)
    private String service;

    @Column(name = "release_version", nullable = false, length = 50)
    private String releaseVersion;

    @Column(nullable = false, length = 50)
    private String environment;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(nullable = false, length = 1000)
    private String details;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "restored_version", length = 50)
    private String restoredVersion;
}
