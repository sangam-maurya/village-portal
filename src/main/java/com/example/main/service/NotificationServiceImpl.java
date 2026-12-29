package com.example.main.service;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.Notification;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.NotificationDto;
import com.example.main.reposetry.NotificationRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import com.example.main.service.Interface.NotificationService;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final VillageUserSignupRepository userRepository;
    private final ModelMapper mapper;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            VillageUserSignupRepository userRepository,
            ModelMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getMyNotifications(String username) {

        logger.info("Fetching notifications for user: {}", username);

        VillageUserSignup user = getUser(username);

        return notificationRepository
                .findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(notification ->
                        mapper.map(notification, NotificationDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {

        logger.info("Fetching unread notification count for user: {}", username);

        VillageUserSignup user = getUser(username);

        return notificationRepository.countByUserAndReadFalse(user);
    }

    @Override
    public NotificationDto markAsRead(Long notificationId, String username) {

        logger.info("Marking notification as read. Notification ID: {}, User: {}",
                notificationId, username);

        VillageUserSignup user = getUser(username);

        Notification notification = notificationRepository
                .findById(notificationId)
                .filter(item -> item.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> {
                    logger.warn("Notification not found or unauthorized. ID: {}, User: {}",
                            notificationId, username);
                    return new ResourceNotFound(
                            "Notification not found with id: " + notificationId);
                });

        // Set read time only when notification is unread
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        Notification savedNotification =
                notificationRepository.save(notification);

        logger.info("Notification marked as read successfully. ID: {}", notificationId);

        return mapper.map(savedNotification, NotificationDto.class);
    }

    private VillageUserSignup getUser(String username) {

        logger.debug("Fetching user details for username: {}", username);

        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.warn("User not found: {}", username);
                    return new ResourceNotFound("User not found: " + username);
                });
    }

    @Override
    public int markAllAsRead(String username) {

        logger.info("Marking all notifications as read for user: {}", username);

        VillageUserSignup user = getUser(username);

        List<Notification> notifications =
                notificationRepository.findByUserAndReadFalse(user);

        LocalDateTime readTime = LocalDateTime.now();

        notifications.forEach(notification -> {
            notification.setRead(true);
            notification.setReadAt(readTime);
        });

        notificationRepository.saveAll(notifications);

        int updatedCount = notifications.size();

        logger.info("All unread notifications marked as read for user: {}. Count: {}",
                username, updatedCount);

        return updatedCount;
    }
    @Override
    public void createNotification(
            VillageUserSignup recipient,
            String title,
            String message) {

        Notification notification = new Notification();

        notification.setUser(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);

        notificationRepository.save(notification);

        logger.info(
                "Notification created successfully for user: {}",
                recipient.getUsername()
        );
    }

}