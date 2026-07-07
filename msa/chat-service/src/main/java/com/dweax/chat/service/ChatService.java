package com.dweax.chat.service;

import com.dweax.chat.domain.ChatMessage;
import com.dweax.chat.domain.ChatRoom;
import com.dweax.chat.dto.ChatMessageResponse;
import com.dweax.chat.dto.ChatRoomResponse;
import com.dweax.chat.messaging.NotificationPublisher;
import com.dweax.chat.messaging.RedisChatPublisher;
import com.dweax.chat.repository.ChatMessageRepository;
import com.dweax.chat.repository.ChatRoomRepository;
import com.dweax.common.event.NotificationEvent;
import com.dweax.common.event.NotificationType;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/** Chat room management and message persistence (MongoDB) with Redis fan-out and RabbitMQ notify. */
@Service
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final RedisChatPublisher chatPublisher;
    private final NotificationPublisher notificationPublisher;

    public ChatService(ChatRoomRepository chatRoomRepository,
                       ChatMessageRepository chatMessageRepository,
                       RedisChatPublisher chatPublisher,
                       NotificationPublisher notificationPublisher) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.chatPublisher = chatPublisher;
        this.notificationPublisher = notificationPublisher;
    }

    /** Creates a chat room. */
    public ChatRoomResponse createRoom(String name) {
        return ChatRoomResponse.from(chatRoomRepository.save(new ChatRoom(name, Instant.now())));
    }

    /** Lists all chat rooms. */
    public List<ChatRoomResponse> listRooms() {
        return chatRoomRepository.findAll().stream().map(ChatRoomResponse::from).toList();
    }

    /**
     * Persists an inbound chat message to MongoDB and fans it out over Redis so every instance
     * broadcasts it to subscribers of the room, then publishes a notification event.
     *
     * @throws BusinessException {@code CHAT_ROOM_NOT_FOUND} if the room does not exist
     */
    public ChatMessageResponse handleIncoming(String roomId, Long senderId, String senderEmail, String content) {
        if (!chatRoomRepository.existsById(roomId)) {
            throw new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND);
        }
        ChatMessage saved = chatMessageRepository.save(
                new ChatMessage(roomId, senderId, senderEmail, content, Instant.now()));
        ChatMessageResponse response = ChatMessageResponse.from(saved);
        chatPublisher.publish(response);
        notificationPublisher.publish(new NotificationEvent(
                senderId, NotificationType.CHAT_MESSAGE, "New message in room " + roomId));
        return response;
    }

    /**
     * Returns a page of a room's message history, newest first.
     *
     * @throws BusinessException {@code CHAT_ROOM_NOT_FOUND} if the room does not exist
     */
    public Page<ChatMessageResponse> history(String roomId, Pageable pageable) {
        if (!chatRoomRepository.existsById(roomId)) {
            throw new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND);
        }
        return chatMessageRepository.findByRoomIdOrderBySentAtDesc(roomId, pageable)
                .map(ChatMessageResponse::from);
    }
}
