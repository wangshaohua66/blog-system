package com.blog.service;

import com.blog.model.Guestbook;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class GuestbookService {
    private static final String DATA_DIR = "data";
    private static final String GUESTBOOK_FILE = "guestbook.json";
    private static final String GUESTBOOK_ID_FILE = "guestbook_id_counter.txt";
    private final ObjectMapper objectMapper;
    private Path dataDir;
    private Path guestbookFilePath;
    private Path guestbookIdFilePath;
    private AtomicLong idCounter;

    public GuestbookService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataDir = Paths.get(DATA_DIR);
        this.guestbookFilePath = this.dataDir.resolve(GUESTBOOK_FILE);
        this.guestbookIdFilePath = this.dataDir.resolve(GUESTBOOK_ID_FILE);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);
            if (Files.exists(guestbookIdFilePath)) {
                idCounter = new AtomicLong(Long.parseLong(Files.readString(guestbookIdFilePath)));
            } else {
                idCounter = new AtomicLong(1);
            }
            if (!Files.exists(guestbookFilePath)) {
                Files.writeString(guestbookFilePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize guestbook storage", e);
        }
    }

    private List<Guestbook> readGuestbooks() {
        try {
            if (!Files.exists(guestbookFilePath)) return new ArrayList<>();
            return objectMapper.readValue(Files.readString(guestbookFilePath), new TypeReference<List<Guestbook>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read guestbook", e);
        }
    }

    private void writeGuestbooks(List<Guestbook> guestbooks) {
        try {
            Files.writeString(guestbookFilePath, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(guestbooks));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write guestbook", e);
        }
    }

    public Guestbook createMessage(Guestbook message) {
        message.setId(idCounter.getAndIncrement());
        try { Files.writeString(guestbookIdFilePath, String.valueOf(idCounter.get())); } catch (IOException e) {}
        List<Guestbook> messages = readGuestbooks();
        messages.add(message);
        writeGuestbooks(messages);
        return message;
    }

    public List<Guestbook> getAllMessages() {
        return readGuestbooks().stream()
                .sorted((m1, m2) -> m2.getCreateTime().compareTo(m1.getCreateTime()))
                .collect(Collectors.toList());
    }

    public List<Guestbook> getApprovedMessages() {
        return readGuestbooks().stream()
                .filter(m -> "APPROVED".equals(m.getStatus()))
                .sorted((m1, m2) -> m2.getCreateTime().compareTo(m1.getCreateTime()))
                .collect(Collectors.toList());
    }

    public boolean approveMessage(Long id) {
        List<Guestbook> messages = readGuestbooks();
        for (Guestbook m : messages) {
            if (m.getId().equals(id)) { m.setStatus("APPROVED"); writeGuestbooks(messages); return true; }
        }
        return false;
    }

    public boolean deleteMessage(Long id) {
        List<Guestbook> messages = readGuestbooks();
        boolean removed = messages.removeIf(m -> m.getId().equals(id));
        if (removed) writeGuestbooks(messages);
        return removed;
    }
}
