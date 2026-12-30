package dev.sorokin.eventmanager.redis;


import com.fasterxml.jackson.databind.ObjectMapper;
import dev.sorokin.eventmanager.location.entity.LocationEntity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

@Configuration
public class CacheConfiguration {


    @Bean
    public RedisTemplate<String, LocationEntity> locationRedisTemplate(
            RedisConnectionFactory redisConnectionFactory,
            ObjectMapper objectMapper
    ) {
        RedisTemplate<String, LocationEntity> redisTemplate = new RedisTemplate<>();

        redisTemplate.setConnectionFactory(redisConnectionFactory);

        Jackson2JsonRedisSerializer<LocationEntity> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, LocationEntity.class);

        redisTemplate.setValueSerializer(serializer);

        return redisTemplate;
    }
}
