package com.tutoroo.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

/**
 * [기능: 파일 저장소 유틸리티]
 * 설명: Base64로 된 오디오 데이터를 받아 서버의 물리적 디스크에 .mp3 파일로 저장합니다.
 */
@Slf4j
@Component
public class FileStore {

    // 파일이 저장될 로컬 경로 (프로젝트 루트/uploads/audio)
    @Value("${file.upload-dir:./uploads/audio/}")
    private String uploadDir;

    public String saveAudio(String base64Audio) {
        try {
            // 1. 디렉토리 생성 (없으면 자동 생성)
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (!created) {
                    log.warn("디렉토리 생성 실패 또는 이미 존재함: {}", uploadDir);
                }
            }

            // 2. 랜덤 파일명 생성 (충돌 방지)
            String fileName = UUID.randomUUID() + ".mp3";
            File destination = new File(directory, fileName);

            // 3. Base64 디코딩 및 파일 쓰기
            byte[] decodedBytes = Base64.getDecoder().decode(base64Audio);
            try (FileOutputStream fos = new FileOutputStream(destination)) {
                fos.write(decodedBytes);
            }

            log.info("오디오 파일 저장 완료: {}", destination.getAbsolutePath());

            // 4. 웹에서 접근 가능한 URL 경로 반환 (/audio/파일명.mp3)
            return "/audio/" + fileName;

        } catch (IOException e) {
            log.error("파일 저장 중 오류 발생: {}", e.getMessage());
            throw new RuntimeException("오디오 파일 저장 실패", e);
        }
    }
}