package dev.sorokin.eventnotificator.notification.repository;

import dev.sorokin.eventnotificator.notification.NotificationEventPayloadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificationEventPayloadRepository extends JpaRepository<NotificationEventPayloadEntity, Long> {
    boolean existsByMessageId(UUID messageId);


    @Modifying
    @Query(value = """
        DELETE FROM notification_event_payloads p
            WHERE NOT EXISTS(
                    SELECT 1
                        FROM notifications n 
                            WHERE n.payload_id = p.id
                )
    """, nativeQuery = true)
    int deletedUnusedPayloads();
}
