package com.dweax.chat.dto;

import jakarta.validation.constraints.NotBlank;

/** Payload for creating a chat room. */
public record ChatRoomCreateRequest(@NotBlank String name) {
}
