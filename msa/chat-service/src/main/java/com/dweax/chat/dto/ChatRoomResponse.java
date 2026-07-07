package com.dweax.chat.dto;

import com.dweax.chat.domain.ChatRoom;

import java.time.Instant;

/** API view of a {@link ChatRoom}. */
public record ChatRoomResponse(String id, String name, Instant createdAt) {

    public static ChatRoomResponse from(ChatRoom room) {
        return new ChatRoomResponse(room.getId(), room.getName(), room.getCreatedAt());
    }
}
