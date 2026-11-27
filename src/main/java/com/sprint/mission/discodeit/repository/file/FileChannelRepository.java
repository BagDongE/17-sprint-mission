package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileChannelRepository implements ChannelRepository {
    private static final String EXTENSION = ".ser";
    private final Path directoryPath;

    public FileChannelRepository() {
        this("data/channels");
    }

    public FileChannelRepository(String directory) {
        this.directoryPath = Paths.get(directory);
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("채널 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID id) {
        return directoryPath.resolve(id.toString() + EXTENSION);
    }

    @Override
    public Channel save(Channel channel) {
        Path filePath = resolveFilePath(channel.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(channel);
            return channel;
        } catch (IOException e) {
            throw new RuntimeException("채널 저장 중 오류가 발생했습니다. id=" + channel.getId(), e);
        }
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (!file.exists()) {
            return Optional.empty();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Channel channel = (Channel) ois.readObject();
            return Optional.ofNullable(channel);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("채널 조회 중 오류가 발생했습니다. id=" + id, e);
        }
    }

    @Override
    public List<Channel> findAll() {
        List<Channel> channels = new ArrayList<>();
        File[] files = directoryPath.toFile().listFiles((dir, name) -> name.endsWith(EXTENSION));
        if (files == null) {
            return channels;
        }
        for (File file : files) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                channels.add((Channel) ois.readObject());
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("전체 채널 조회 중 오류가 발생했습니다. file=" + file.getName(), e);
            }
        }
        return channels;
    }

    @Override
    public void deleteById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("채널 파일 삭제에 실패했습니다. id=" + id);
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return resolveFilePath(id).toFile().exists();
    }
}