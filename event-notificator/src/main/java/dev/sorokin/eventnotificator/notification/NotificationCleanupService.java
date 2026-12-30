package dev.sorokin.eventnotificator.notification;

import dev.sorokin.eventnotificator.notification.repository.NotificationEventPayloadRepository;
import dev.sorokin.eventnotificator.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationCleanupService {

    private final NotificationRepository notificationRepository;
    private final NotificationEventPayloadRepository payloadRepository;

    @Transactional
    public void deleteExpiredNotifications() {
        LocalDateTime expirationDate = LocalDateTime.now().minusDays(7);

        int deletedNotifications = notificationRepository
                .deleteReadNotificationOlderThan(expirationDate);

        int deletedPayloads = payloadRepository.deletedUnusedPayloads();

        log.info(
                "Cleanup completed: notifications={}, payloads={}",
                deletedNotifications,
                deletedPayloads
        );
    }
}
