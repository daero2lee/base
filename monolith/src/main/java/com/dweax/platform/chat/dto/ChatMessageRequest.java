package com.dweax.platform.chat.dto;

import jakarta.validation.constraints.NotBlank;

/** Inbound STOMP chat message body (the room id comes from the destination path). */
public record ChatMessageRequest(@NotBlank String content) {
}
