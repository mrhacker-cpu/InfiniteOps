package com.infiniteops.release.entity;

import com.infiniteops.release.enums.ReleaseState;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "release_audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReleaseAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "release_id", nullable = false)
    private UUID releaseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_state", length = 50)
    private ReleaseState fromState;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_state", nullable = false, length = 50)
    private ReleaseState toState;

    @Column(name = "changed_by", nullable = false, length = 100)
    private String changedBy;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(length = 255)
    private String notes;
}
