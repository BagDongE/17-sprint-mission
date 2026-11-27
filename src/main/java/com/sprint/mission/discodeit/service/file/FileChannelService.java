package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileChannelService implements ChannelService {

    private final Path directoryPath;

    public FileChannelService() {
        this(Paths.get("data", "channels"));
    }

    public FileChannelService(Path directoryPath) {
        this.directoryPath = directoryPath;
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new IllegalStateException("채널 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID channelId) {
        return directoryPath.resolve(channelId.toString() + ".ser");
    }

    private void saveToFile(Channel channel) {
        Path filePath = resolveFilePath(channel.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(channel);
        } catch (IOException e) {
            throw new IllegalStateException("채널 파일 저장 중 오류가 발생했습니다: " + channel.getId(), e);
        }
    }

    private Channel readFromFile(Path filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Channel) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("채널 파일 읽기 중 오류가 발생했습니다: " + filePath, e);
        }
    }

    @Override
    public Channel create(ChannelType type, String channelname, String description) {
        Channel channel = new Channel(type, channelname, description);
        saveToFile(channel);
        return channel;
    }

    @Override
    public Channel find(UUID channelId) {
        Path filePath = resolveFilePath(channelId);
        if (!Files.exists(filePath)) {
            return null;
        }
        return readFromFile(filePath);
    }

    @Override
    public List<Channel> findAll() {
        File dir = directoryPath.toFile();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
        List<Channel> channels = new ArrayList<>();
        if (files == null) {
            return channels;
        }
        for (File file : files) {
            channels.add(readFromFile(file.toPath()));
        }
        return channels;
    }

    @Override
    public Channel update(UUID channelId, String channelname, String description) {
        Channel channel = find(channelId);
        if (channel == null) {
            throw new NoSuchElementException("채널을 찾을 수 없습니다: " + channelId);
        }
        channel.update(channelname, description);
        saveToFile(channel);
        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        Path filePath = resolveFilePath(channelId);
        if (!Files.exists(filePath)) {
            throw new NoSuchElementException("채널을 찾을 수 없습니다: " + channelId);
        }
        try {
            Files.delete(filePath);
        } catch (IOException e) {
            throw new IllegalStateException("채널 파일 삭제 중 오류가 발생했습니다: " + channelId, e);
        }
    }
}