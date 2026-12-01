package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileChannelService implements ChannelService {

    private final Path filePath = Path.of("file-data", "channels.ser");


    @SuppressWarnings("unchecked")
    private Map<UUID, Channel> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, Channel>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }


    private void save(Map<UUID, Channel> data) {
        try {
            Files.createDirectories(filePath.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public Channel create(ChannelType type, String channelname, String description) {
        Map<UUID, Channel> data = load();
        Channel channel = new Channel(type, channelname, description);
        data.put(channel.getId(), channel);
        save(data);
        return channel;
    }

    @Override
    public Channel find(UUID channelId) {
        Channel channel = load().get(channelId);
        if (channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(load().values());
    }

    @Override
    public Channel update(UUID channelId, String channelname, String description) {
        Map<UUID, Channel> data = load();
        Channel channel = data.get(channelId);
        if (channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        channel.update(channelname, description);
        save(data);
        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        Map<UUID, Channel> data = load();
        if (data.remove(channelId) == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        save(data);
    }
}