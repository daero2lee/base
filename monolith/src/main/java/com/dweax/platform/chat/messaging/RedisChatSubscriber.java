package com.dweax.platform.chat.messaging;

import com.dweax.platform.chat.dto.ChatMessageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Receives chat messages fanned out over Redis and relays them to the STOMP broker
 * destination {@code /topic/chat/{roomId}} for delivery to connected clients.
 */
@Component
public class RedisChatSubscriber implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(RedisChatSubscriber.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    public RedisChatSubscriber(SimpMessagingTemplate messagingTemplate, ObjectMapper objectMapper) {
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            ChatMessageResponse payload = objectMapper.readValue(body, ChatMessageResponse.class);
            messagingTemplate.convertAndSend("/topic/chat/" + payload.roomId(), payload);
        } catch (IOException ex) {
            log.error("Failed to relay chat message from Redis to STOMP broker", ex);
        }
    }
}
