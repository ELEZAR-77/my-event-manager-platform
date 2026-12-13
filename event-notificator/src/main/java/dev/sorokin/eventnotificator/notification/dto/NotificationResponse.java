package dev.sorokin.eventnotificator.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long notificationId,
        String type,
        Long eventId,
        LocalDateTime createdAt,
        boolean isRead,
        String message,
        NotificationPayload payload
) {
}
