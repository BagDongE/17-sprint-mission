package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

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
import java.util.UUID;

public class FileMessageService implements MessageService {

    private final Path directoryPath;
    private final UserService userService;
    private final ChannelService channelService;

    public FileMessageService(UserService userService, ChannelService channelService) {
        this(Paths.get("data", "messages"), userService, channelService);
    }

    public FileMessageService(Path directoryPath, UserService userService, ChannelService channelService) {
        this.directoryPath = directoryPath;
        this.userService = userService;
        this.channelService = channelService;
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new IllegalStateException("메시지 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID messageId) {
        return directoryPath.resolve(messageId.toString() + ".ser");
    }

    private void saveToFile(Message message) {
        Path filePath = resolveFilePath(message.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(message);
        } catch (IOException e) {
            throw new IllegalStateException("메시지 파일 저장 중 오류가 발생했습니다: " + message.getId(), e);
        }
    }

    private Message readFromFile(Path filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Message) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("메시지 파일 읽기 중 오류가 발생했습니다: " + filePath, e);
        }
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        userService.find(authorId);
        channelService.find(channelId);

        Message message = new Message(content, channelId, authorId);
        saveToFile(message);
        return message;
    }

    @Override
    public Message find(UUID messageId) {
        Path filePath = resolveFilePath(messageId);
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다: " + messageId);
        }
        return readFromFile(filePath);
    }

    @Override
    public List<Message> findAll() {
        File dir = directoryPath.toFile();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
        List<Message> messages = new ArrayList<>();
        if (files == null) {
            return messages;
        }
        for (File file : files) {
            messages.add(readFromFile(file.toPath()));
        }
        return messages;
    }

    @Override
    public Message update(UUID messageId, String content) {
        Message message = find(messageId);
        message.update(content);
        saveToFile(message);
        return message;
    }

    @Override
    public void delete(UUID messageId) {
        Path filePath = resolveFilePath(messageId);
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다: " + messageId);
        }
        try {
            Files.delete(filePath);
        } catch (IOException e) {
            throw new IllegalStateException("메시지 파일 삭제 중 오류가 발생했습니다: " + messageId, e);
        }
    }
}