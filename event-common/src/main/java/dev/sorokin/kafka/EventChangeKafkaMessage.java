package dev.sorokin.kafka;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class EventChangeKafkaMessage {
    private UUID messageId;
    private String eventType;
    private Long eventId;
    private LocalDateTime occurredAt;
    private Long ownerId;
    private Long changedById;
    private List<Long> subscribers;
    private List<ChangeItem> changes;

    public UUID getMessageId() {
        return messageId;
    }

    public String getEventType() {
        return eventType;
    }

    public Long getEventId() {
        return eventId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public Long getChangedById() {
        return changedById;
    }

    public List<Long> getSubscribers() {
        return subscribers;
    }

    public List<ChangeItem> getChanges() {
        return changes;
    }

    public EventChangeKafkaMessage(UUID messageId, String eventType, Long eventId, LocalDateTime occurredAt, Long ownerId, Long changedById, List<Long> subscribers, List<ChangeItem> changes) {
        this.messageId = messageId;
        this.eventType = eventType;
        this.eventId = eventId;
        this.occurredAt = occurredAt;
        this.ownerId = ownerId;
        this.changedById = changedById;
        this.subscribers = subscribers;
        this.changes = changes;
    }
}
