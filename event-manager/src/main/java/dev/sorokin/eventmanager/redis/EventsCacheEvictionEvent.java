package dev.sorokin.eventmanager.redis;

import java.util.List;

public record EventsCacheEvictionEvent(List<Long> eventIds) {
}
