package com.dweax.platform.chat.service;

import com.dweax.platform.chat.domain.ChatMessage;
import com.dweax.platform.chat.domain.ChatRoom;
import com.dweax.platform.chat.dto.ChatMessageResponse;
import com.dweax.platform.chat.dto.ChatRoomResponse;
import com.dweax.platform.chat.messaging.RedisChatPublisher;
import com.dweax.platform.chat.repository.ChatMessageRepository;
import com.dweax.platform.chat.repository.ChatRoomRepository;
import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.notification.domain.NotificationType;
import com.dweax.platform.notification.dto.NotificationEvent;
import com.dweax.platform.notification.messaging.NotificationPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Chat room management and message persistence with Redis fan-out. */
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
    @Transactional
    public ChatRoomResponse createRoom(String name) {
        return ChatRoomResponse.from(chatRoomRepository.save(new ChatRoom(name)));
    }

    /** Lists all chat rooms. */
    @Transactional(readOnly = true)
    public List<ChatRoomResponse> listRooms() {
        return chatRoomRepository.findAll().stream().map(ChatRoomResponse::from).toList();
    }

    /**
     * Persists an inbound chat message to MongoDB and fans it out over Redis so every instance
     * broadcasts it to subscribers of the room.
     *
     * @throws BusinessException {@code CHAT_ROOM_NOT_FOUND} if the room does not exist
     */
    public ChatMessageResponse handleIncoming(Long roomId, Long senderId, String senderEmail, String content) {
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

    /** Returns a page of a room's message history, newest first. */
    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> history(Long roomId, Pageable pageable) {
        if (!chatRoomRepository.existsById(roomId)) {
            throw new BusinessException(ErrorCode.CHAT_ROOM_NOT_FOUND);
        }
        return chatMessageRepository.findByRoomIdOrderBySentAtDesc(roomId, pageable)
                .map(ChatMessageResponse::from);
    }
}
