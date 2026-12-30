package dev.sorokin.eventmanager.events.dto;

public interface EventSubscriberProjection {
    Long getEventId();
    Long getSubscriberId();
}
