package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileUserRepository implements UserRepository {
    private static final String EXTENSION = ".ser";
    private final Path directoryPath;

    public FileUserRepository() {
        this("data/users");
    }

    public FileUserRepository(String directory) {
        this.directoryPath = Paths.get(directory);
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("사용자 저장 디렉터리를 생성할 수 없습니다: " + directoryPath, e);
        }
    }

    private Path resolveFilePath(UUID id) {
        return directoryPath.resolve(id.toString() + EXTENSION);
    }

    @Override
    public User save(User user) {
        Path filePath = resolveFilePath(user.getId());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(user);
            return user;
        } catch (IOException e) {
            throw new RuntimeException("사용자 저장 중 오류가 발생했습니다. id=" + user.getId(), e);
        }
    }

    @Override
    public Optional<User> findById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (!file.exists()) {
            return Optional.empty();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            User user = (User) ois.readObject();
            return Optional.ofNullable(user);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("사용자 조회 중 오류가 발생했습니다. id=" + id, e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        File[] files = directoryPath.toFile().listFiles((dir, name) -> name.endsWith(EXTENSION));
        if (files == null) {
            return users;
        }
        for (File file : files) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                users.add((User) ois.readObject());
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("전체 사용자 조회 중 오류가 발생했습니다. file=" + file.getName(), e);
            }
        }
        return users;
    }

    @Override
    public boolean existsById(UUID id) {
        return resolveFilePath(id).toFile().exists();
    }

    @Override
    public void deleteById(UUID id) {
        File file = resolveFilePath(id).toFile();
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("사용자 파일 삭제에 실패했습니다. id=" + id);
        }
    }
}