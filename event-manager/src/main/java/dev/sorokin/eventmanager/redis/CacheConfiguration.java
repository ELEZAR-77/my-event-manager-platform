package dev.sorokin.eventmanager.redis;


import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.sorokin.eventmanager.events.enity.Event;
import dev.sorokin.eventmanager.location.entity.Location;
import dev.sorokin.eventmanager.location.entity.LocationEntity;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfiguration {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory redisConnectionFactory,
            ObjectMapper objectMapper
    ) {

        // Сериализатор для одной Location
        Jackson2JsonRedisSerializer<Location> locationSerializer = new Jackson2JsonRedisSerializer<>(
                objectMapper,
                Location.class
        );

        // Сериализатор для List<Location>
        JavaType locationListType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, Location.class);

        Jackson2JsonRedisSerializer<List<Location>> locationListSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, locationListType);

        // Сериализатор для Event
        Jackson2JsonRedisSerializer<Event> eventSerializer = new Jackson2JsonRedisSerializer<>(
                objectMapper,
                Event.class
        );


        // Сериализатор для List<Event>

        JavaType eventListType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, Event.class);

        Jackson2JsonRedisSerializer<List<Event>> eventListSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, eventListType);

        RedisCacheConfiguration defaultConfiguration =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(5));

        RedisCacheConfiguration locationConfiguration =
                defaultConfiguration.serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(locationSerializer)
                );

        RedisCacheConfiguration locationListConfiguration =
                defaultConfiguration.serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(locationListSerializer)
                );

        RedisCacheConfiguration eventConfiguration =
                defaultConfiguration.serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(eventSerializer)
                );

        RedisCacheConfiguration eventListConfiguration =
                defaultConfiguration.serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(eventListSerializer)
                );

        Map<String, RedisCacheConfiguration> cacheConfigurations =
                Map.of(
                        "locations-by-id", locationConfiguration,
                        "locations-list", locationListConfiguration,
                        "events-by-id", eventConfiguration,
                        "events-list", eventListConfiguration,
                        "events-by-owner", eventListConfiguration
                );

        return RedisCacheManager.builder(redisConnectionFactory)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }

    @Bean
    public CacheErrorHandler cacheErrorHandler(
            RedisCacheErrorHandler redisCacheErrorHandler
    ) {
        return redisCacheErrorHandler;
    }
}
