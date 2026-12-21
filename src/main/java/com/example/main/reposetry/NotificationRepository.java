
package com.example.main.reposetry;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import com.example.main.entity.Notification;
import com.example.main.entity.VillageUserSignup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderByCreatedAtDesc(
            VillageUserSignup user);

    long countByUserAndReadFalse(VillageUserSignup user);

    List<Notification> findByUserAndReadFalse(
            VillageUserSignup user);

    void deleteByUser_Id(Long userId);
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.read = true AND (n.readAt IS NULL OR n.readAt <= :cutoff)")
    int deleteOldReadNotifications(@Param("cutoff") LocalDateTime cutoff);

}
