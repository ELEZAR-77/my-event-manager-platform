package dev.sorokin.eventnotificator.notification.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationPayload(
         UUID messageId,
         String eventType,

         Long eventId,

         String eventName,

         LocalDateTime occurredAt,

         Long ownerId,
         Long changeById,

         JsonNode changes
) {
}
