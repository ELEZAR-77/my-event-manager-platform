package dev.sorokin.eventnotificator.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationCleanupScheduler {

    private final NotificationCleanupService cleanupService;

    // 0 0 3 * * * - каждый день в 3:00
    @Scheduled(cron = "0 * * * * *")
    public void cleanupNotifications() {
        log.info("Starting notification cleanup...");

        cleanupService.deleteExpiredNotifications();
    }
}
