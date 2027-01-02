package dev.sorokin.eventmanager.redis;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RedisCacheErrorHandler extends SimpleCacheErrorHandler {

    @Override
    public void handleCacheGetError(
            @NonNull RuntimeException exception,
            @NonNull Cache cache,
            @NonNull Object key
    ) {
        log.warn(
                "Redis GET error. Cache: {}, key: {}. Using DB instead.",
                cache.getName(),
                key,
                exception
        );
    }


    @Override
    public void handleCachePutError(
            @NonNull RuntimeException exception,
            Cache cache,
            @NonNull Object key,
            @Nullable Object value
    ) {
        log.warn(
                "Redis PUT error. Cache: {}, key: {}.",
                cache.getName(),
                key,
                exception
        );
    }

    @Override
    public void handleCacheEvictError(
            @NonNull RuntimeException exception,
            Cache cache,
            @NonNull Object key
    ) {
        log.warn(
                "Redis PUT error. Cache: {}, key: {}.",
                cache.getName(),
                key,
                exception
        );
    }

    @Override
    public void handleCacheClearError(
            @NonNull RuntimeException exception,
            Cache cache) {
        log.warn(
                "Redis PUT error. Cache: {}.",
                cache.getName(),
                exception
        );
    }
}
