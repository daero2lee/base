package com.dweax.platform.chat.messaging;

import com.dweax.platform.chat.dto.ChatMessageResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes saved chat messages onto a per-room Redis channel so that every application
 * instance (not only the one that received the STOMP frame) can broadcast it to its
 * subscribers. See {@link RedisChatSubscriber} for the consuming side.
 */
@Component
public class RedisChatPublisher {

    /** Channel per room; {@link RedisChatSubscriber} subscribes to {@code chat.room.*}. */
    public static final String CHANNEL_PREFIX = "chat.room.";
    public static final String CHANNEL_PATTERN = "chat.room.*";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisChatPublisher(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(ChatMessageResponse message) {
        try {
            String payload = objectMapper.writeValueAsString(message);
            redisTemplate.convertAndSend(CHANNEL_PREFIX + message.roomId(), payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize chat message for Redis publish", ex);
        }
    }
}
