package com.blog.service;

import com.blog.model.Media;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MediaService {
    private static final String DATA_DIR = "data";
    private static final String UPLOAD_DIR = "uploads";
    private static final String MEDIA_FILE = "media.json";
    private static final String MEDIA_ID_FILE = "media_id_counter.txt";

    private final ObjectMapper objectMapper;
    private final Path dataDir;
    private final Path uploadDir;
    private final Path mediaFilePath;
    private final Path mediaIdFilePath;
    private AtomicLong idCounter;

    public MediaService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataDir = Paths.get(DATA_DIR);
        this.uploadDir = dataDir.resolve(UPLOAD_DIR);
        this.mediaFilePath = dataDir.resolve(MEDIA_FILE);
        this.mediaIdFilePath = dataDir.resolve(MEDIA_ID_FILE);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);
            Files.createDirectories(uploadDir);
            if (Files.exists(mediaIdFilePath)) {
                idCounter = new AtomicLong(Long.parseLong(Files.readString(mediaIdFilePath)));
            } else {
                idCounter = new AtomicLong(1);
            }
            if (!Files.exists(mediaFilePath)) {
                Files.writeString(mediaFilePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize media storage", e);
        }
    }

    private List<Media> readMedia() {
        try {
            if (!Files.exists(mediaFilePath)) return new ArrayList<>();
            return objectMapper.readValue(Files.readString(mediaFilePath), new TypeReference<List<Media>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read media", e);
        }
    }

    private void writeMedia(List<Media> mediaList) {
        try {
            Files.writeString(mediaFilePath, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(mediaList));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write media", e);
        }
    }

    public Media uploadFile(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String extension = originalName != null && originalName.contains(".") 
                ? originalName.substring(originalName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID().toString() + extension;
        
        Path filePath = uploadDir.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        Media media = new Media();
        media.setId(idCounter.getAndIncrement());
        media.setFileName(fileName);
        media.setOriginalName(originalName);
        media.setFilePath("/api/media/" + fileName);
        media.setFileSize(file.getSize());
        media.setMimeType(file.getContentType());
        
        // 判断文件类型
        String contentType = file.getContentType();
        if (contentType != null && contentType.startsWith("image/")) {
            media.setFileType("IMAGE");
        } else if (contentType != null && contentType.startsWith("video/")) {
            media.setFileType("VIDEO");
        } else {
            media.setFileType("DOCUMENT");
        }

        try { Files.writeString(mediaIdFilePath, String.valueOf(idCounter.get())); } catch (IOException e) {}
        
        List<Media> mediaList = readMedia();
        mediaList.add(media);
        writeMedia(mediaList);

        return media;
    }

    public List<Media> getAllMedia() {
        return readMedia();
    }

    public boolean deleteMedia(Long id) {
        List<Media> mediaList = readMedia();
        Media toDelete = null;
        for (Media m : mediaList) {
            if (m.getId().equals(id)) {
                toDelete = m;
                break;
            }
        }
        
        if (toDelete != null) {
            try {
                Files.deleteIfExists(uploadDir.resolve(toDelete.getFileName()));
            } catch (IOException e) {}
            mediaList.remove(toDelete);
            writeMedia(mediaList);
            return true;
        }
        return false;
    }
}
