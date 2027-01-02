package dev.sorokin.eventmanager.location.service;

import dev.sorokin.eventmanager.events.enity.EventEntity;
import dev.sorokin.eventmanager.events.repository.EventRepository;
import dev.sorokin.eventmanager.events.service.EventService;
import dev.sorokin.eventmanager.exceptions.EventCapacityOverflowException;
import dev.sorokin.eventmanager.exceptions.LocationHasEventsException;
import dev.sorokin.eventmanager.location.converter.LocationMapper;
import dev.sorokin.eventmanager.location.entity.Location;
import dev.sorokin.eventmanager.exceptions.LocationNameIsAlreadyExist;
import dev.sorokin.eventmanager.location.entity.LocationEntity;
import dev.sorokin.eventmanager.location.repository.LocationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationService {

    private final EventRepository eventRepository;
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    @CacheEvict(
            value = {"locations-list"},
            allEntries = true
    )
    public Location createLocation(Location location) {

        if (locationRepository.existsByName(location.name())) {
            throw new LocationNameIsAlreadyExist(
                    "Location with name " + location.name() + " already exists"
            );
        }


        var entity = locationRepository.save(locationMapper.domainToEntity(location));

        System.out.println(entity);

        return locationMapper.entityToDomain(entity);
    }


    @Cacheable(
            value = "locations-list",
            key = "'all'"
    )
    public List<Location> getAllLocations() {
        List<LocationEntity> locations = locationRepository.findAll();
        return locations
                .stream()
                .map(locationMapper::entityToDomain)
                .toList();
    }

    @CacheEvict(
            value = {"locations-list", "locations-by-id"},
            allEntries = true
    )
    @Transactional
    public Location updateLocation(Long id, Location location) {

        var entity = locationRepository.findByIdForModify(id).orElseThrow(
                () -> new EntityNotFoundException("Entity with id %s not found".formatted(id))
        );

        if (location.name() != null) {
            entity.setName(location.name());
        }

        if (location.address() != null) {
            entity.setAddress(location.address());
        }

        if (location.capacity() != null) {
            var locationEvents = eventRepository.findAllByLocationId(id);
            for (EventEntity event : locationEvents) {
                if (event.getMaxPlaces() > location.capacity()) {
                    throw new EventCapacityOverflowException(
                            "Location capacity cannot be less then event max places"
                    );
                }
            }
            entity.setCapacity(location.capacity());
        }

        if (location.description() != null) {
            entity.setDescription(location.description());
        }

        return locationMapper.entityToDomain(entity);
    }

    @Cacheable(
            value = "locations-by-id",
            key = "#id"
    )
    public Location getLocationById(Long id) {

        var entity = locationRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Entity with id %s not found".formatted(id))
        );

        return locationMapper.entityToDomain(entity);
    }


    @CacheEvict(
            value = {"locations-list", "locations-by-id"},
            allEntries = true
    )
    public void deleteLocationById(Long id) {

        LocationEntity location = locationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Location with id: " + id + " not found"
                ));

        if (eventRepository.existsByLocation_Id(id)) {
            throw new LocationHasEventsException(
                    "Cannot delete location while events are linked to it"
            );
        }

        locationRepository.delete(location);
    }
}
