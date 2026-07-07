package com.dweax.platform.chat.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** A chat message persisted in the MongoDB {@code chat_messages} collection. */
@Document(collection = "chat_messages")
public class ChatMessage {

    @Id
    private String id;
    private Long roomId;
    private Long senderId;
    private String senderEmail;
    private String content;
    private Instant sentAt;

    protected ChatMessage() {
    }

    public ChatMessage(Long roomId, Long senderId, String senderEmail, String content, Instant sentAt) {
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderEmail = senderEmail;
        this.content = content;
        this.sentAt = sentAt;
    }

    public String getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getContent() {
        return content;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
