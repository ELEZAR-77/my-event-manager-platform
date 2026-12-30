package dev.sorokin.eventnotificator.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.sorokin.eventnotificator.notification.dto.MarkNotificationsAsReadRequest;
import dev.sorokin.eventnotificator.notification.dto.NotificationResponse;
import dev.sorokin.eventnotificator.notification.mapper.NotificationMapper;
import dev.sorokin.eventnotificator.notification.repository.NotificationEventPayloadRepository;
import dev.sorokin.eventnotificator.notification.repository.NotificationRepository;
import dev.sorokin.kafka.EventChangeKafkaMessage;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationEventPayloadRepository notificationEventPayloadRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final NotificationMapper notificationMapper;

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

    public List<NotificationResponse> getUndreadNotifications() {
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();


        List<NotificationEntity> entity = notificationRepository.findAllByUserIdAndIsReadFalse(userId);

        return entity
                .stream()
                .map(instance -> notificationMapper.entityToDto(instance, "Событие было изменено"))
                .toList();
    }

    @Transactional
    public String markNotificationsAsRead(MarkNotificationsAsReadRequest request) {
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (request.notificationIds().isEmpty()) {
            return "Вы не пометили ни одну нотификацию для прочтения";
        }

        List<NotificationEntity> notifications = notificationRepository.findAllByNotificationIdsAndUserId(request.notificationIds(), userId);

        if (notifications.isEmpty()) {
            return "Уведомления не найдены";
        }

        int updateCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (NotificationEntity notification : notifications) {
            if (!notification.isRead()) {
                notification.setRead(true);
                notification.setReadAt(now);
                updateCount++;
            }
        }

        if (updateCount == 0) {
            return "Все выбранные уведомления уже прочитаны";
        }


        return "Нотификации успешно помечены как прочитанные";
    }
}
