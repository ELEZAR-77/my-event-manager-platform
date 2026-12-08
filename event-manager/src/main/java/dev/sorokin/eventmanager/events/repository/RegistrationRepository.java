package dev.sorokin.eventmanager.events.repository;

import dev.sorokin.eventmanager.events.dto.EventSubscriberProjection;
import dev.sorokin.eventmanager.events.enity.RegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<RegistrationEntity, Long> {
    boolean existsByEventIdAndUserId(Long eventId, Long userId);

    @Query("""
        SELECT r from RegistrationEntity r
                WHERE r.event.id = :eventId
        """)
    Optional<RegistrationEntity> findByEventId(Long eventId);


    @Query("""
        SELECT r.event.id
                from RegistrationEntity r
                        where r.user.id = :userId
        """)
    List<Long> findEventIdsByUserId(@Param("userId") Long userId);

    @Query("""
    SELECT r.user.id
        from RegistrationEntity r
            where r.event.id = :eventId
    """)
    List<Long> findSubscribersByEventId(@Param("eventId") Long eventId);

    @Query("""
        SELECT r.event.id AS eventId, r.user.id AS subscriberId
            from RegistrationEntity r
                where r.event.id IN :eventIds
    """)
    List<EventSubscriberProjection> findSubscribersByEventIds(
            @Param("eventIds") Collection<Long> eventIds
    );
}