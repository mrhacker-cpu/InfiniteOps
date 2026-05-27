package com.infiniteops.deployment.repository;

import com.infiniteops.deployment.entity.Deployment;
import com.infiniteops.deployment.enums.DeploymentState;
import com.infiniteops.deployment.enums.TargetEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, UUID> {
    
    // Crucial for the Smart Rollback Engine: fetches the last stable version successfully deployed in the environment
    Optional<Deployment> findFirstByEnvironmentAndStatusOrderByCompletedAtDesc(TargetEnvironment environment, DeploymentState status);

    List<Deployment> findAllByOrderByTriggeredAtDesc();
}
