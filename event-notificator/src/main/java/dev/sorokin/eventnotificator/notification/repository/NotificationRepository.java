package dev.sorokin.eventnotificator.notification.repository;

import dev.sorokin.eventnotificator.notification.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    @Query("""
        SELECT n from NotificationEntity n
            join fetch n.payload
                where n.userId = :userId
                    and n.isRead = false
    """)
    List<NotificationEntity> findAllByUserIdAndIsReadFalse(Long userId);

    @Query("""
        SELECT n from NotificationEntity n
            where n.userId = :userId
                and n.id IN :notificationIds
    """)
    List<NotificationEntity> findAllByNotificationIdsAndUserId(
            @Param("notificationIds") Collection<Long> notificationIds,
            @Param("userId") Long userId
    );

    @Modifying
    @Query("""
        DELETE from NotificationEntity n
            where n.isRead = true
                and n.readAt < :expirationDate
    """)
    int deleteReadNotificationOlderThan(
            @Param("expirationDate")LocalDateTime expirationDate
    );
}
