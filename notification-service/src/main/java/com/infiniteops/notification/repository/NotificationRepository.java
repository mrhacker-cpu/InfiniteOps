package com.infiniteops.notification.repository;

import com.infiniteops.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findAllByOrderByTimestampDesc();
    List<Notification> findAllByReadOrderByTimestampDesc(boolean read);
    long countByRead(boolean read);
}
