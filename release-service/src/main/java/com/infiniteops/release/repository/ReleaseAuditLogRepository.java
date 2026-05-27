package com.infiniteops.release.repository;

import com.infiniteops.release.entity.ReleaseAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReleaseAuditLogRepository extends JpaRepository<ReleaseAuditLog, UUID> {
    List<ReleaseAuditLog> findAllByReleaseIdOrderByChangedAtDesc(UUID releaseId);
}
