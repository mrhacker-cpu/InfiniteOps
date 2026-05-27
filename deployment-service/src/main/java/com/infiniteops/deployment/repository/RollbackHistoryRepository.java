package com.infiniteops.deployment.repository;

import com.infiniteops.deployment.entity.RollbackHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RollbackHistoryRepository extends JpaRepository<RollbackHistory, UUID> {
    List<RollbackHistory> findAllByOrderByTriggeredAtDesc();
}
