package dev.sorokin.eventmanager.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class EventCacheEvictionListener {

    private final CacheManager cacheManager;


    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCacheEviction(EventsCacheEvictionEvent event) {

        Cache eventsById = cacheManager.getCache("events-by-id");
        if (eventsById != null) {
            event.eventIds().forEach(eventsById::evict);
        }

        Cache eventsList = cacheManager.getCache("events-list");
        if (eventsList != null) {
            eventsList.clear();
        }

        Cache eventsByOwner = cacheManager.getCache("events-by-owner");
        if (eventsByOwner != null) {
            eventsByOwner.clear();
        }
    }
}
