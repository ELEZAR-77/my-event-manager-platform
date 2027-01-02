package dev.sorokin.eventmanager.events.service;

import dev.sorokin.eventmanager.events.dto.EventCreateRequestDto;
import dev.sorokin.eventmanager.events.dto.EventFilterRequestDto;
import dev.sorokin.eventmanager.events.dto.EventSubscriberProjection;
import dev.sorokin.eventmanager.events.dto.EventUpdateRequestDto;
import dev.sorokin.eventmanager.events.enity.Event;
import dev.sorokin.eventmanager.events.enity.EventEntity;
import dev.sorokin.eventmanager.events.enums.EventStatus;
import dev.sorokin.eventmanager.events.mapper.EventMapper;
import dev.sorokin.eventmanager.events.repository.EventRepository;
import dev.sorokin.eventmanager.events.repository.RegistrationRepository;
import dev.sorokin.eventmanager.exceptions.EventCapacityOverflowException;
import dev.sorokin.eventmanager.exceptions.EventStatusException;
import dev.sorokin.eventmanager.exceptions.EventsDateConflictException;
import dev.sorokin.eventmanager.exceptions.InvalidEventDataException;
import dev.sorokin.eventmanager.kafka.EventMessageSender;
import dev.sorokin.eventmanager.location.entity.LocationEntity;
import dev.sorokin.eventmanager.location.repository.LocationRepository;
import dev.sorokin.eventmanager.redis.EventsCacheEvictionEvent;
import dev.sorokin.eventmanager.user.entity.UserEntity;
import dev.sorokin.eventmanager.user.serivce.UserService;
import dev.sorokin.kafka.ChangeItem;
import dev.sorokin.kafka.EventChangeKafkaMessage;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class EventService {


    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final LocationRepository locationRepository;
    private final UserService userService;
    private final EventMessageSender eventMessageSender;
    private final RegistrationRepository registrationRepository;
    private final OwnerCacheService ownerCacheService;
    private final ApplicationEventPublisher eventPublisher;

    @CacheEvict(
            value = {"events-list", "events-by-owner"},
            allEntries = true
    )
    public Event createEvent(EventCreateRequestDto request) {

        if (eventRepository.existsByName(request.name())) {
            throw new EntityExistsException(
                    "Event with name=%s already exists!"
                            .formatted(request.name())
            );
        }

        LocationEntity location = locationRepository.findById(request.locationId()).orElseThrow(
                () -> new EntityNotFoundException("Location with id=%s is not found".formatted(request.locationId()))
        );

        UserEntity owner = userService.getCurrentAuthenticateUserEntity();

        var events = getEventsByLocationId(location.getId());
        if (!events.isEmpty()) {
            events.forEach(
                    event -> {
                        if (event.getStartAt().equals(request.date())) {
                            throw new EventsDateConflictException("Location is already occupied at this time");
                        }
                    }
            );
        }

        if (!request.date().isAfter(LocalDateTime.now())) {
            throw new InvalidEventDataException("Event date must be in the future");
        }
        if (request.maxPlaces() > location.getCapacity()) {
            throw new EventCapacityOverflowException("Event max places cannot be greater then location capacity");
        }

        EventEntity eventEntity = new EventEntity(
                null,
                request.name(),
                request.date(),
                request.duration(),
                request.maxPlaces(),
                0,
                request.cost(),
                EventStatus.WAIT_START,
                location,
                owner,
                List.of()
        );

        var savedEvent = eventRepository.save(eventEntity);

        return eventMapper.entityToDomain(savedEvent);
    }

    @Transactional
    public boolean startExpiredEvents(LocalDateTime now, int pageSize) {
        // Теперь тут будет только 0-я страница, железно
        List<EventEntity> events = eventRepository.findEventsToStart(
                now,
                PageRequest.of(0, pageSize)
        );

        if (events.isEmpty()) {
            return false;
        }

        for (EventEntity event : events) {
            event.setEventStatus(EventStatus.STARTED);
        }

        List<EventSubscriberProjection> subscriberRows =
                registrationRepository.findSubscribersByEventIds(events.stream()
                        .map(EventEntity::getId)
                        .toList()
                );

        Map<Long, List<Long>> subscribersByEventId = subscriberRows.stream()
                        .collect(Collectors.groupingBy(
                                EventSubscriberProjection::getEventId,
                                Collectors.mapping(
                                        EventSubscriberProjection::getSubscriberId,
                                        Collectors.toList()
                                )
                        ));

        events.forEach(event -> {
            event.setEventStatus(EventStatus.STARTED);


            EventChangeKafkaMessage message = new EventChangeKafkaMessage(
                    UUID.randomUUID(),
                    EventStatus.EVENT_UPDATED.name(),
                    event.getId(),
                    event.getName(),
                    now,
                    event.getOwner().getId(),
                    null,
                    subscribersByEventId.get(event.getId()) == null ?
                            List.of() :
                            subscribersByEventId.get(event.getId()),
                    List.of(new ChangeItem(
                            "eventStatus",
                            EventStatus.WAIT_START,
                            event.getEventStatus()
                    ))
            );

            eventMessageSender.sendEvent(message);
        });

        List<Long> eventIds = events
                .stream()
                .map(EventEntity::getId)
                .toList();

        // публикую событие на инвалидацию мероприятий
        eventPublisher.publishEvent(
                new EventsCacheEvictionEvent(eventIds)
        );

        return true;
    }

    @Transactional
    public int finishExpiredEvents(LocalDateTime now, int pageSize, int page) {

        List<EventEntity> events = eventRepository.findStartedEvents(now, PageRequest.of(page, pageSize));

        if (events.isEmpty()) {
            return 0;
        }


        List<EventSubscriberProjection> subscriberRows =
                registrationRepository.findSubscribersByEventIds(events.stream()
                        .map(EventEntity::getId)
                        .toList()
                );

        Map<Long, List<Long>> subscribersByEventId = subscriberRows.stream()
                .collect(Collectors.groupingBy(
                        EventSubscriberProjection::getEventId,
                        Collectors.mapping(
                                EventSubscriberProjection::getSubscriberId,
                                Collectors.toList()
                        )
                ));

        for (EventEntity event : events) {
            if (!now.isBefore(event.getStartAt()
                    .plusMinutes(event.getDurationMinutes()))
            ) {
                event.setEventStatus(EventStatus.FINISHED);

                EventChangeKafkaMessage message = new EventChangeKafkaMessage(
                        UUID.randomUUID(),
                        EventStatus.EVENT_UPDATED.name(),
                        event.getId(),
                        event.getName(),
                        now,
                        event.getOwner().getId(),
                        null,
                        subscribersByEventId.get(event.getId()) == null ?
                                List.of() :
                                subscribersByEventId.get(event.getId()),
                        List.of(new ChangeItem(
                                "eventStatus",
                                EventStatus.STARTED,
                                event.getEventStatus()
                        ))
                );

                List<Long> eventIds = events
                        .stream()
                        .map(EventEntity::getId)
                        .toList();

                // публикую событие на инвалидацию мероприятий
                eventPublisher.publishEvent(
                        new EventsCacheEvictionEvent(eventIds)
                );

                eventMessageSender.sendEvent(message);
            }
        }

        List<Long> eventIds = events
                .stream()
                .map(EventEntity::getId)
                .toList();

        // публикую событие на инвалидацию мероприятий
        eventPublisher.publishEvent(
                new EventsCacheEvictionEvent(eventIds)
        );

        return events.size();
    }

    @Caching(evict = {
            @CacheEvict(value = "events-by-id", key = "#eventId"),
            @CacheEvict(value = "events-list", allEntries = true),
            @CacheEvict(value = "events-by-owner", allEntries = true)
    })
    @Transactional
    public void eventCancel(Long eventId) {

        var event = findByIdOrThrow(eventId);
        var currentUser = userService.getCurrentAuthenticateUserEntity();

        switch (event.getEventStatus()){
            case EventStatus.STARTED:
                log.error("The event has already started: user login={}, event id{}", currentUser.getLogin(), eventId);
                throw new EventStatusException("The event already start!");

            case EventStatus.CANCELLED:
                log.error("The event has already been cancelled: User login={}, event id={} ", currentUser.getLogin(), eventId);
                throw new EventStatusException("The event has been cancelled");

            case EventStatus.FINISHED:
                log.error("The event has been finished: user login={}, event id={} ", currentUser.getLogin(), eventId);
                throw new EventStatusException("The event has been finished");

            case EventStatus.WAIT_START:
                event.setEventStatus(EventStatus.CANCELLED);

                List<Long> subscribers = registrationRepository.findSubscribersByEventId(eventId);

                log.info("Current userId: {}", currentUser.getId());

                EventChangeKafkaMessage message = new EventChangeKafkaMessage(
                        UUID.randomUUID(),
                        EventStatus.EVENT_UPDATED.name(),
                        event.getId(),
                        event.getName(),
                        LocalDateTime.now(),
                        event.getOwner().getId(), // ownerId
                        currentUser.getId(), // changedBy
                        subscribers,
                        List.of(new ChangeItem(
                                "eventStatus",
                                EventStatus.WAIT_START,
                                event.getEventStatus()
                        ))
                );

                eventMessageSender.sendEvent(message);
        }
    }

    // Относится только к эндпоинту GetMapping
    @Cacheable(
            value = "events-by-id",
            key = "#eventId"
    )
    public Event getEventById(Long eventId) {
        var event = findByIdOrThrow(eventId);

        return eventMapper.entityToDomain(event);
    }

    @Caching(evict = {
            @CacheEvict(value = "events-by-id", key = "#eventId"),
            @CacheEvict(value = "events-list", allEntries = true),
            @CacheEvict(value = "events-by-owner", allEntries = true)
    })
    @Transactional
    public Event updateEvent(
            Long eventId,
            EventUpdateRequestDto updateRequestDto
    ) {

        var eventToUpdate = eventRepository.findByIdForUpdate(eventId).orElseThrow(
                () -> new EntityNotFoundException("Event with id: %s not found".formatted(eventId))
        );

        var location = locationRepository.findById(updateRequestDto.locationId()).orElseThrow(
                () -> new EntityNotFoundException("Location with id %s not found".formatted(updateRequestDto.locationId()))
        );

        if (updateRequestDto.maxPlaces() > location.getCapacity()) {
            throw new EventCapacityOverflowException("Event max places cannot be greater then location capacity");
        }

        if (eventToUpdate.getEventStatus() != EventStatus.WAIT_START) {
            throw new EventStatusException(
                    "Only upcoming events can be updated"
            );
        }

        if (updateRequestDto.maxPlaces() < eventToUpdate.getOccupiedPlaces()) {
            throw new InvalidEventDataException(
                    "Max places cannot be less than occupied places"
            );
        }

        if (!updateRequestDto.date().isAfter(LocalDateTime.now())) {
            throw new InvalidEventDataException(
                    "Event date must be in the future"
            );
        }

        List<ChangeItem> changes = new ArrayList<>();

        addChange(changes, "name",
                eventToUpdate.getName(),
                updateRequestDto.name()
        );

        addChange(changes, "maxPlaces",
                eventToUpdate.getMaxPlaces(),
                updateRequestDto.maxPlaces()
        );

        addChange(changes, "startsAt",
                eventToUpdate.getStartAt(),
                updateRequestDto.date()
        );

        addChange(changes, "cost",
                eventToUpdate.getCost(),
                updateRequestDto.cost()
        );

        addChange(changes, "durationMinutes",
                eventToUpdate.getDurationMinutes(),
                updateRequestDto.duration()
        );

        addChange(changes, "locationId",
                eventToUpdate.getLocation().getId(),
                updateRequestDto.locationId()
        );


        eventToUpdate.setName(updateRequestDto.name());
        eventToUpdate.setMaxPlaces(updateRequestDto.maxPlaces());
        eventToUpdate.setStartAt(updateRequestDto.date());
        eventToUpdate.setCost(updateRequestDto.cost());
        eventToUpdate.setDurationMinutes(updateRequestDto.duration());
        eventToUpdate.setLocation(location);


        Event event = eventMapper.entityToDomain(eventToUpdate);

        List<Long> subscribers = registrationRepository.findSubscribersByEventId(eventId);
        log.info("SUBSCRIBERS OF EVENT: eventId={} subscribers={}", eventId, subscribers);

        eventMessageSender.sendEvent(new EventChangeKafkaMessage(
                UUID.randomUUID(),
                EventStatus.EVENT_UPDATED.name(),
                event.id(),
                event.name(),
                LocalDateTime.now(),
                event.ownerId(),
                userService.getCurrentAuthenticateUserEntity().getId(),
                subscribers,
                changes
        ));

        return event;
    }

    @Cacheable(
            value = "events-list",
            key = "#filterRequestDto"
    )
    public List<Event> searchEvents(EventFilterRequestDto filterRequestDto) {

        validateRange(filterRequestDto.placesMin(), filterRequestDto.placesMax(), "places");
        validateRange(filterRequestDto.costMin(), filterRequestDto.costMax(), "cost");
        validateRange(filterRequestDto.durationMin(), filterRequestDto.durationMax(), "duration");

        return eventRepository.findByFiler(
                filterRequestDto.name(),
                filterRequestDto.placesMin(),
                filterRequestDto.placesMax(),
                filterRequestDto.dateStartAfter(),
                filterRequestDto.dateStartBefore(),
                filterRequestDto.costMin(),
                filterRequestDto.costMax(),
                filterRequestDto.durationMin(),
                filterRequestDto.durationMax(),
                filterRequestDto.locationId(),
                filterRequestDto.eventStatus())
                    .stream()
                    .map(eventMapper::entityToDomain)
                    .toList();
    }

    public List<Event> getOwnerEvents() {

        Long ownerId = userService.getCurrentAuthenticateUserEntity().getId();

        return ownerCacheService.getOwnerEventsByOwnerId(ownerId);
    }

    public EventEntity findByIdOrThrow(Long eventId) {

        return eventRepository.findById(eventId).orElseThrow(
                () -> new EntityNotFoundException("Event with id: %s not found".formatted(eventId))
        );
    }

    public boolean isOwner(Long eventId) {
        Long currentUserId = userService.getCurrentAuthenticateUserEntity().getId();

        var event = findByIdOrThrow(eventId);

        return event.getOwner().getId().equals(currentUserId);
    }

    private void validateRange(Integer min, Integer max, String field) {
        if (min != null && max != null && min > max) {
            throw new InvalidEventDataException(
                    field + " minimum cannot exceed maximum"
            );
        }
    }

    public EventEntity findByIdForUpdateWithLock(Long eventId) {
        return eventRepository.findByIdForUpdate(eventId).orElseThrow(
                () -> new EntityNotFoundException("Event with id: %s not found".formatted(eventId))
        );
    }

    private List<EventEntity> getEventsByLocationId(Long locationId) {
        return eventRepository.findAllByLocationId(locationId);
    }

    public List<EventEntity> getEventsByIdIn(Collection<Long> ids) {
        return eventRepository.findAllByIdInWithDetails(ids);
    }

    private <T> void addChange(
            List<ChangeItem> changes,
            String field,
            T oldValue,
            T newValue
    ) {
        if (!Objects.equals(oldValue, newValue)) {
            changes.add(new ChangeItem(
                    field,
                    oldValue,
                    newValue
            ));
        }
    }
}
