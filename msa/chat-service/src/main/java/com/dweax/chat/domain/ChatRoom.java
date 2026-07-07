package com.dweax.chat.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** A chat room stored in MongoDB. In the MSA layout chat owns no relational store. */
@Document(collection = "chat_rooms")
public class ChatRoom {

    @Id
    private String id;
    private String name;
    private Instant createdAt;

    protected ChatRoom() {
    }

    public ChatRoom(String name, Instant createdAt) {
        this.name = name;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
