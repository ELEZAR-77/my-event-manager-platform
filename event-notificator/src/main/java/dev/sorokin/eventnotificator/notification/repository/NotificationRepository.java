package dev.sorokin.eventnotificator.notification.repository;

import dev.sorokin.eventnotificator.notification.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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
}
