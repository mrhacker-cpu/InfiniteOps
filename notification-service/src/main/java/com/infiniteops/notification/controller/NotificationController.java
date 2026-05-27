package com.infiniteops.notification.controller;

import com.infiniteops.notification.dto.ApiResponse;
import com.infiniteops.notification.dto.ErrorResponse;
import com.infiniteops.notification.entity.Notification;
import com.infiniteops.notification.exception.ResourceNotFoundException;
import com.infiniteops.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification Alerting Controller", description = "Endpoints for retrieving system alert lists, unread counts, and changing read status")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all alert notifications", description = "Retrieves all notifications ordered by timestamp descending.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<Notification>>> getAll() {
        log.info("REST request to list all notifications");
        List<Notification> alerts = notificationRepository.findAllByOrderByTimestampDesc();
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", alerts));
    }

    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get unread alerts details", description = "Retrieves only the unread notifications ordered by timestamp descending.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<List<Notification>>> getUnread() {
        log.info("REST request to fetch unread notifications");
        List<Notification> unreadAlerts = notificationRepository.findAllByReadOrderByTimestampDesc(false);
        return ResponseEntity.ok(ApiResponse.success("Unread notifications retrieved successfully", unreadAlerts));
    }

    @GetMapping("/unread/count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get unread alert count", description = "Returns the integer count of unread alert notifications in the system.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        log.info("REST request to get unread notification count");
        long count = notificationRepository.countByRead(false);
        return ResponseEntity.ok(ApiResponse.success("Unread count retrieved successfully", count));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mark alert as read", description = "Marks a specific notification UUID as read.",
            security = {@SecurityRequirement(name = "Bearer JWT")})
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable UUID id) {
        log.info("REST request to mark notification {} as read", id);
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification alert not found with ID: " + id));

        notification.setRead(true);
        Notification updated = notificationRepository.save(notification);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read successfully", updated));
    }
}
