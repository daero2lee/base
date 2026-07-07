package com.dweax.platform.chat.service;

import com.dweax.platform.chat.domain.ChatMessage;
import com.dweax.platform.chat.dto.ChatMessageResponse;
import com.dweax.platform.chat.messaging.RedisChatPublisher;
import com.dweax.platform.chat.repository.ChatMessageRepository;
import com.dweax.platform.chat.repository.ChatRoomRepository;
import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.notification.messaging.NotificationPublisher;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for {@link ChatService} (mocked repositories and publisher). */
class ChatServiceTest {

    private final ChatRoomRepository roomRepository = mock(ChatRoomRepository.class);
    private final ChatMessageRepository messageRepository = mock(ChatMessageRepository.class);
    private final RedisChatPublisher publisher = mock(RedisChatPublisher.class);
    private final NotificationPublisher notificationPublisher = mock(NotificationPublisher.class);
    private final ChatService chatService =
            new ChatService(roomRepository, messageRepository, publisher, notificationPublisher);

    @Test
    void handleIncoming_persistsAndPublishes() {
        when(roomRepository.existsById(1L)).thenReturn(true);
        when(messageRepository.save(any(ChatMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChatMessageResponse response = chatService.handleIncoming(1L, 5L, "s@dweax.com", "hi");

        assertThat(response.roomId()).isEqualTo(1L);
        assertThat(response.senderEmail()).isEqualTo("s@dweax.com");
        assertThat(response.content()).isEqualTo("hi");
        verify(publisher, times(1)).publish(any(ChatMessageResponse.class));
    }

    @Test
    void handleIncoming_throws_whenRoomMissing() {
        when(roomRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> chatService.handleIncoming(9L, 5L, "s@dweax.com", "hi"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CHAT_ROOM_NOT_FOUND);
    }
}
