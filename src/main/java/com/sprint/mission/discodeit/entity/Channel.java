package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;

public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;
    private final ChannelType type;
    private String channelname;
    private String description;

    public Channel(ChannelType type, String channelname, String description) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.type = type;
        this.channelname = channelname;
        this.description = description;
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

    public ChannelType getType() {
        return type;
    }

    public String getChannelname() {
        return channelname;
    }

    public String getDescription() {
        return description;
    }
    public void update(String channelname, String description){
        this.channelname = channelname;
        this.description = description;
    }
    @Override
    public  String toString() {
        return "Chanel{name='" + channelname + "'type='" + type + "'dsecription='" + description + "'}";
    }
}