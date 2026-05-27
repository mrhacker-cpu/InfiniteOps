package com.infiniteops.deployment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deployment_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeploymentLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "deployment_id", nullable = false)
    private UUID deploymentId;

    @Column(name = "stage_name", nullable = false, length = 150)
    private String stageName;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "log_message", nullable = false, length = 1000)
    private String logMessage;

    @Column(nullable = false)
    private Instant timestamp;
}
