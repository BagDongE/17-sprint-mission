package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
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
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileUserService implements UserService {

    private final Path directoryPath;

    public FileUserService() {
        this(Paths.get("data", "users"));
    }

    public FileUserService(Path directoryPath) {
        this.directoryPath = directoryPath;
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new IllegalStateException("사용자 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID userId) {
        return directoryPath.resolve(userId.toString() + ".ser");
    }

    private void saveToFile(User user) {
        Path filePath = resolveFilePath(user.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(user);
        } catch (IOException e) {
            throw new IllegalStateException("사용자 파일 저장 중 오류가 발생했습니다: " + user.getId(), e);
        }
    }

    private User readFromFile(Path filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (User) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("사용자 파일 읽기 중 오류가 발생했습니다: " + filePath, e);
        }
    }

    @Override
    public User create(String username, String email, String password) {
        User user = new User(username, email, password);
        saveToFile(user);
        return user;
    }

    @Override
    public User find(UUID userId) {
        Path filePath = resolveFilePath(userId);
        if (!Files.exists(filePath)) {
            return null;
        }
        return readFromFile(filePath);
    }

    @Override
    public List<User> findAll() {
        File dir = directoryPath.toFile();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
        List<User> users = new ArrayList<>();
        if (files == null) {
            return users;
        }
        for (File file : files) {
            users.add(readFromFile(file.toPath()));
        }
        return users;
    }

    @Override
    public User update(UUID userId, String username, String emaill, String password) {
        User user = find(userId);
        if (user == null) {
            throw new NoSuchElementException("사용자를 찾을 수 없습니다: " + userId);
        }
        user.update(username, emaill, password);
        saveToFile(user);
        return user;
    }

    @Override
    public void delete(UUID userId) {
        Path filePath = resolveFilePath(userId);
        if (!Files.exists(filePath)) {
            throw new NoSuchElementException("사용자를 찾을 수 없습니다: " + userId);
        }
        try {
            Files.delete(filePath);
        } catch (IOException e) {
            throw new IllegalStateException("사용자 파일 삭제 중 오류가 발생했습니다: " + userId, e);
        }
    }
}