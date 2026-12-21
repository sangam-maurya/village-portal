package com.example.main.controller;

import com.example.main.payload.NotificationDto;
import com.example.main.service.Interface.NotificationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getMyNotifications(
            Authentication authentication) {

        logger.info("Received request to fetch notifications for user: {}", authentication.getName());

        return ResponseEntity.ok(
                notificationService.getMyNotifications(
                        authentication.getName()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        logger.info("Received request to fetch unread notification count for user: {}", authentication.getName());

        return ResponseEntity.ok(
                notificationService.getUnreadCount(
                        authentication.getName()));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationDto> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        logger.info("Received request to mark notification {} as read for user: {}", id, authentication.getName());

        return ResponseEntity.ok(
                notificationService.markAsRead(
                        id, authentication.getName()));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(Authentication authentication) {

        logger.info("Received request to mark all notifications as read for user: {}", authentication.getName());

        int updatedCount = notificationService.markAllAsRead(authentication.getName());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", updatedCount + " notifications marked as read successfully.");
        response.put("totalRead", updatedCount);

        return ResponseEntity.ok(response);
    }

}