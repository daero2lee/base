package com.dweax.platform.chat.dto;

import com.dweax.platform.chat.domain.ChatMessage;

import java.time.Instant;

/** View of a chat message used for realtime broadcast, Redis fan-out and REST history. */
public record ChatMessageResponse(
        String id,
        Long roomId,
        Long senderId,
        String senderEmail,
        String content,
        Instant sentAt) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getRoomId(),
                message.getSenderId(),
                message.getSenderEmail(),
                message.getContent(),
                message.getSentAt());
    }
}
