package com.dweax.chat.controller;

import com.dweax.chat.config.StompPrincipal;
import com.dweax.chat.dto.ChatMessageRequest;
import com.dweax.chat.service.ChatService;
import com.dweax.common.security.AuthPrincipal;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/**
 * STOMP endpoint for inbound chat messages. Clients send to {@code /app/chat/{roomId}}; persisted
 * messages are broadcast to subscribers of {@code /topic/chat/{roomId}} via Redis fan-out, so this
 * handler does not return a value.
 */
@Controller
public class ChatStompController {

    private final ChatService chatService;

    public ChatStompController(ChatService chatService) {
        this.chatService = chatService;
    }

    @MessageMapping("/chat/{roomId}")
    public void send(@DestinationVariable String roomId,
                     @Valid @Payload ChatMessageRequest request,
                     Principal principal) {
        AuthPrincipal sender = ((StompPrincipal) principal).user();
        chatService.handleIncoming(roomId, sender.id(), sender.email(), request.content());
    }
}
