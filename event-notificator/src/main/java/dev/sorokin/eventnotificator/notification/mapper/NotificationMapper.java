package dev.sorokin.eventnotificator.notification.mapper;

import dev.sorokin.eventnotificator.notification.NotificationEntity;
import dev.sorokin.eventnotificator.notification.dto.NotificationPayload;
import dev.sorokin.eventnotificator.notification.dto.NotificationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationMapper {

    public NotificationResponse entityToDto(NotificationEntity notification, String message) {
        return new NotificationResponse(
                notification.getId(),
                notification.getPayload().getEventType(),
                notification.getPayload().getEventId(),
                notification.getCreatedAt(),
                notification.isRead(),
                message,
                new NotificationPayload(
                        notification.getPayload().getMessageId(),
                        notification.getPayload().getEventType(),
                        notification.getPayload().getEventId(),
                        notification.getPayload().getEventName(),
                        notification.getPayload().getOccurredAt(),
                        notification.getPayload().getOwnerId(),
                        notification.getPayload().getChangeById(),
                        notification.getPayload().getPayloadJson()
                )
        );
    }
}
