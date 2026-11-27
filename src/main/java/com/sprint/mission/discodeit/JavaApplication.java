package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.*;
import com.sprint.mission.discodeit.service.*;
import com.sprint.mission.discodeit.service.file.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

public class JavaApplication {

    private static final Path DATA_DIR = Paths.get("data");

    public static void main(String[] args) {
        resetDataDirectory(DATA_DIR);

        UserService userService = new FileUserService();
        ChannelService channelService = new FileChannelService();
        MessageService messageService = new FileMessageService(userService, channelService);

        // === 1. User 테스트 ===
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        User buzz = userService.create("buzz", "buzz@codeit.com", "buzz1234");

        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        userService.update(woody.getId(), "woody2", "woody@codeit.com", "woody4567");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        userService.delete(woody.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        // === 2. Channel 테스트 ===
        Channel general = channelService.create(ChannelType.PUBLIC, "수다쟁이", "자유 채널");
        Channel secret = channelService.create(ChannelType.PRIVATE, "쉿비밀이야", "비밀 채널");

        System.out.println("채널 단건 조회: " + channelService.find(general.getId()));
        System.out.println("채널 다건 조회: " + channelService.findAll().size() + "개");

        channelService.update(general.getId(), "야옹이방", "고양이 정보공유 채널");
        System.out.println("채널 수정 후: " + channelService.find(general.getId()));

        channelService.delete(general.getId());
        System.out.println("채널 삭제 후: " + channelService.findAll().size() + "개");
        try {
            channelService.find(general.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 삭제 확인: " + e.getMessage());
        }

        // === 3. Message 테스트 ===
        Message msg1 = messageService.create("안녕하세요!", secret.getId(), buzz.getId());
        messageService.create("반갑습니다!", secret.getId(), buzz.getId());

        try {
            messageService.create("없는 사용자 테스트", secret.getId(), woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("없는 사용자 예외 확인: " + e.getMessage());
        }

        try {
            messageService.create("없는 채널 테스트", general.getId(), buzz.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("없는 채널 예외 확인: " + e.getMessage());
        }

        System.out.println("메시지 단건 조회: " + messageService.find(msg1.getId()));
        System.out.println("메시지 다건 조회: " + messageService.findAll().size() + "개");

        messageService.update(msg1.getId(), "날씨가 좋네요");
        System.out.println("메시지 수정 후: " + messageService.find(msg1.getId()));

        messageService.delete(msg1.getId());
        System.out.println("메시지 삭제 후: " + messageService.findAll().size() + "개");
        try {
            messageService.find(msg1.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("메시지 삭제 확인: " + e.getMessage());
        }
    }

    private static void resetDataDirectory(Path dir) {
        if (!Files.exists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new IllegalStateException("테스트 디렉터리 정리 실패: " + path, e);
                        }
                    });
        } catch (IOException e) {
            throw new IllegalStateException("테스트 디렉터리 순회 실패: " + dir, e);
        }
    }
}