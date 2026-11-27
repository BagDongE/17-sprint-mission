package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileMessageRepository implements MessageRepository {
    private static final String EXTENSION = ".ser";
    private final Path directoryPath;

    public FileMessageRepository() {
        this("data/messages");
    }

    public FileMessageRepository(String directory) {
        this.directoryPath = Paths.get(directory);
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("메시지 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID id) {
        return directoryPath.resolve(id.toString() + EXTENSION);
    }

    @Override
    public Message save(Message message) {
        Path filePath = resolveFilePath(message.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(message);
            return message;
        } catch (IOException e) {
            throw new RuntimeException("메시지 저장 중 오류가 발생했습니다. id=" + message.getId(), e);
        }
    }

    @Override
    public Optional<Message> findById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (!file.exists()) {
            return Optional.empty();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Message message = (Message) ois.readObject();
            return Optional.ofNullable(message);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("메시지 조회 중 오류가 발생했습니다. id=" + id, e);
        }
    }

    @Override
    public List<Message> findAll() {
        List<Message> messages = new ArrayList<>();
        File[] files = directoryPath.toFile().listFiles((dir, name) -> name.endsWith(EXTENSION));
        if (files == null) {
            return messages;
        }
        for (File file : files) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                messages.add((Message) ois.readObject());
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("전체 메시지 조회 중 오류가 발생했습니다. file=" + file.getName(), e);
            }
        }
        return messages;
    }

    @Override
    public void deleteById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("메시지 파일 삭제에 실패했습니다. id=" + id);
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return resolveFilePath(id).toFile().exists();
    }
}