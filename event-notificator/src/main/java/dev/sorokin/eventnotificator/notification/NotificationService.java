package dev.sorokin.eventnotificator.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.sorokin.eventnotificator.notification.repository.NotificationEventPayloadRepository;
import dev.sorokin.eventnotificator.notification.repository.NotificationRepository;
import dev.sorokin.kafka.EventChangeKafkaMessage;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationEventPayloadRepository notificationEventPayloadRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public void createNotificationEvent(EventChangeKafkaMessage message) {

        if (notificationEventPayloadRepository.existsByMessageId(message.getMessageId())) {
            throw new EntityNotFoundException(
                    "Notification event payload with messageId=%s not found"
                    .formatted(message.getMessageId())
            );
        }

        // Если получателей нет, персональные уведомления создавать незачем
        if (message.getSubscribers().isEmpty()) {
            return;
        }

        NotificationEventPayloadEntity payload = new NotificationEventPayloadEntity(
                null,
                message.getMessageId(),
                message.getEventType(),
                message.getEventId(),
                message.getEventName(),
                message.getOccurredAt(),
                message.getOwnerId(),
                message.getChangedById(),
                objectMapper.valueToTree(message.getChanges())
        );

        notificationEventPayloadRepository.save(payload);

        // Персональные уведомления
        LocalDateTime createdAt = LocalDateTime.now();

        List<NotificationEntity> notifications = message.getSubscribers()
                .stream()
                .distinct()
                .map(userId -> new NotificationEntity(
                        null,
                        userId,
                        false,
                        createdAt,
                        null,
                        payload
                ))
                .toList();

        notificationRepository.saveAll(notifications);
    }

    public List<NotificationEntity> getUndreadNotifications() {
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return notificationRepository.findAllByUserIdAndIsReadFalse(userId);
    }
}
