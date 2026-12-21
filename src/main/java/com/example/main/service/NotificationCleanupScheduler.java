package com.example.main.service;

import com.example.main.reposetry.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class NotificationCleanupScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationCleanupScheduler.class);

    private final NotificationRepository notificationRepository;

    public NotificationCleanupScheduler(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void deleteOldReadNotifications() {

        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(1);

        int deletedCount =
                notificationRepository.deleteOldReadNotifications(cutoff);

        if (deletedCount > 0) {
            logger.info("{} read notifications deleted successfully.",
                    deletedCount);
        }
    }
}