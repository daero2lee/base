package com.dweax.platform.chat.controller;

import com.dweax.platform.chat.dto.ChatMessageResponse;
import com.dweax.platform.chat.dto.ChatRoomCreateRequest;
import com.dweax.platform.chat.dto.ChatRoomResponse;
import com.dweax.platform.chat.service.ChatService;
import com.dweax.platform.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API for chat room management and message history. */
@RestController
@RequestMapping("/api/chat/rooms")
public class ChatRoomController {

    private final ChatService chatService;

    public ChatRoomController(ChatService chatService) {
        this.chatService = chatService;
    }

    /** Creates a chat room. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChatRoomResponse> create(@Valid @RequestBody ChatRoomCreateRequest request) {
        return ApiResponse.ok(chatService.createRoom(request.name()));
    }

    /** Lists all chat rooms. */
    @GetMapping
    public ApiResponse<List<ChatRoomResponse>> list() {
        return ApiResponse.ok(chatService.listRooms());
    }

    /** Returns a page of a room's message history (newest first). */
    @GetMapping("/{id}/messages")
    public ApiResponse<Page<ChatMessageResponse>> messages(@PathVariable Long id, Pageable pageable) {
        return ApiResponse.ok(chatService.history(id, pageable));
    }
}
