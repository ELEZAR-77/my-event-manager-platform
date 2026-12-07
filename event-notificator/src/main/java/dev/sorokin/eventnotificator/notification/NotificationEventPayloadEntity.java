package dev.sorokin.eventnotificator.notification;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notification_event_payloads")
public class NotificationEventPayloadEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID messageId;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private LocalDateTime occurredAt;

    private Long ownerId;
    private Long changeById;

    @Column(nullable = false, columnDefinition = "jsonb")
    private String payloadJson;
}
