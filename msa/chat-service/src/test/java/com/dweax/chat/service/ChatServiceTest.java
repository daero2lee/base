package com.dweax.chat.service;

import com.dweax.chat.domain.ChatMessage;
import com.dweax.chat.dto.ChatMessageResponse;
import com.dweax.chat.messaging.NotificationPublisher;
import com.dweax.chat.messaging.RedisChatPublisher;
import com.dweax.chat.repository.ChatMessageRepository;
import com.dweax.chat.repository.ChatRoomRepository;
import com.dweax.common.event.NotificationEvent;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for {@link ChatService} (mocked repositories and publishers). */
class ChatServiceTest {

    private final ChatRoomRepository roomRepository = mock(ChatRoomRepository.class);
    private final ChatMessageRepository messageRepository = mock(ChatMessageRepository.class);
    private final RedisChatPublisher publisher = mock(RedisChatPublisher.class);
    private final NotificationPublisher notificationPublisher = mock(NotificationPublisher.class);
    private final ChatService chatService =
            new ChatService(roomRepository, messageRepository, publisher, notificationPublisher);

    @Test
    void handleIncoming_persists_fansOut_andNotifies() {
        when(roomRepository.existsById("r1")).thenReturn(true);
        when(messageRepository.save(any(ChatMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChatMessageResponse response = chatService.handleIncoming("r1", 5L, "s@dweax.com", "hi");

        assertThat(response.roomId()).isEqualTo("r1");
        assertThat(response.senderEmail()).isEqualTo("s@dweax.com");
        assertThat(response.content()).isEqualTo("hi");
        verify(publisher, times(1)).publish(any(ChatMessageResponse.class));
        verify(notificationPublisher, times(1)).publish(any(NotificationEvent.class));
    }

    @Test
    void handleIncoming_throws_whenRoomMissing() {
        when(roomRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> chatService.handleIncoming("missing", 5L, "s@dweax.com", "hi"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CHAT_ROOM_NOT_FOUND);
    }
}
