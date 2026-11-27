package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;
    private String content;
    private UUID chanelId;
    private UUID authorId;

    public Message(String content, UUID chanelId, UUID authorId) {
        this.id = UUID.randomUUID();
        this.createdAt =System.currentTimeMillis();
        this.content = content;
        this.chanelId = chanelId;
        this.authorId = authorId;
    }

    public UUID getId() {
        return id;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public String getContent() {
        return content;
    }

    public UUID getChanelId() {
        return chanelId;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public void update(String content){
        this.content = content;
        this.updatedAt = System.currentTimeMillis();
    }
    @Override
    public  String toString() {
        return "Message{ChanelId='" + chanelId + "'AuthorId='" + authorId + "'Content='" + content + "'}";
    }
}
