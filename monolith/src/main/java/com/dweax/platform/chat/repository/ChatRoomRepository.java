package com.dweax.platform.chat.repository;

import com.dweax.platform.chat.domain.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

/** PostgreSQL access for chat rooms. */
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
}
