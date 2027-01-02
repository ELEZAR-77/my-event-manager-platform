package dev.sorokin.eventmanager.events.service;

import dev.sorokin.eventmanager.events.enity.Event;
import dev.sorokin.eventmanager.events.mapper.EventMapper;
import dev.sorokin.eventmanager.events.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OwnerCacheService {

    private final EventRepository eventRepository;

    private final EventMapper eventMapper;

    @Cacheable(
            value = "events-by-owner",
            key = "#ownerId"
    )
    public List<Event> getOwnerEventsByOwnerId(Long ownerId) {
        var events = eventRepository.findCurrentUserEvents(ownerId)
                .stream()
                .map(eventMapper::entityToDomain)
                .toList();

        if (events.isEmpty()) {
            throw new EntityNotFoundException("Events not found");
        }

        return events;
    }
}
