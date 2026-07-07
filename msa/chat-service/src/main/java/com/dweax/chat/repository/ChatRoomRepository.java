package com.dweax.chat.repository;

import com.dweax.chat.domain.ChatRoom;
import org.springframework.data.mongodb.repository.MongoRepository;

/** MongoDB access for chat rooms. */
public interface ChatRoomRepository extends MongoRepository<ChatRoom, String> {
}
