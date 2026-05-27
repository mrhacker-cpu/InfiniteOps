package com.infiniteops.release.entity;

import com.infiniteops.release.enums.ReleaseState;
import com.infiniteops.release.enums.TargetEnvironment;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "releases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Release {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_environment", nullable = false, length = 50)
    private TargetEnvironment targetEnvironment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ReleaseState status;

    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "approved_at")
    private Instant approvedAt;
}
