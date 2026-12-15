package dev.sorokin.kafka;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class EventChangeKafkaMessage {
    private UUID messageId;
    private String eventType;
    private Long eventId;
    private String eventName;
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

    public String getEventName() {
        return eventName;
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

    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public void setChangedById(Long changedById) {
        this.changedById = changedById;
    }

    public void setSubscribers(List<Long> subscribers) {
        this.subscribers = subscribers;
    }

    public void setChanges(List<ChangeItem> changes) {
        this.changes = changes;
    }

    public EventChangeKafkaMessage() {
    }

    public EventChangeKafkaMessage(UUID messageId, String eventType, Long eventId, String eventName, LocalDateTime occurredAt, Long ownerId, Long changedById, List<Long> subscribers, List<ChangeItem> changes) {
        this.messageId = messageId;
        this.eventType = eventType;
        this.eventId = eventId;
        this.eventName = eventName;
        this.occurredAt = occurredAt;
        this.ownerId = ownerId;
        this.changedById = changedById;
        this.subscribers = subscribers;
        this.changes = changes;
    }

    @Override
    public String toString() {
        return "EventChangeKafkaMessage{" +
                "messageId=" + messageId +
                ", eventType='" + eventType + '\'' +
                ", eventId=" + eventId +
                ", occurredAt=" + occurredAt +
                ", ownerId=" + ownerId +
                ", changedById=" + changedById +
                ", subscribers=" + subscribers +
                ", changes=" + changes +
                '}';
    }
}
