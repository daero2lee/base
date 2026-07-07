package com.dweax.platform.chat.dto;

import com.dweax.platform.chat.domain.ChatRoom;

import java.time.Instant;

/** API view of a {@link ChatRoom}. */
public record ChatRoomResponse(Long id, String name, Instant createdAt) {

    public static ChatRoomResponse from(ChatRoom room) {
        return new ChatRoomResponse(room.getId(), room.getName(), room.getCreatedAt());
    }
}
