package com.blog.service;

import com.blog.model.Comment;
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
public class CommentService {
    private static final String DATA_DIR = "data";
    private static final String COMMENTS_FILE = "comments.json";
    private static final String COMMENT_ID_FILE = "comment_id_counter.txt";
    private final ObjectMapper objectMapper;
    private Path dataDir;
    private Path commentsFilePath;
    private Path commentIdFilePath;
    private AtomicLong idCounter;

    public CommentService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataDir = Paths.get(DATA_DIR);
        this.commentsFilePath = this.dataDir.resolve(COMMENTS_FILE);
        this.commentIdFilePath = this.dataDir.resolve(COMMENT_ID_FILE);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);
            if (Files.exists(commentIdFilePath)) {
                idCounter = new AtomicLong(Long.parseLong(Files.readString(commentIdFilePath)));
            } else {
                idCounter = new AtomicLong(1);
            }
            if (!Files.exists(commentsFilePath)) {
                Files.writeString(commentsFilePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize comment storage", e);
        }
    }

    private List<Comment> readComments() {
        try {
            if (!Files.exists(commentsFilePath)) return new ArrayList<>();
            return objectMapper.readValue(Files.readString(commentsFilePath), new TypeReference<List<Comment>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read comments", e);
        }
    }

    private void writeComments(List<Comment> comments) {
        try {
            Files.writeString(commentsFilePath, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(comments));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write comments", e);
        }
    }

    public Comment createComment(Comment comment) {
        comment.setId(idCounter.getAndIncrement());
        try { Files.writeString(commentIdFilePath, String.valueOf(idCounter.get())); } catch (IOException e) {}
        List<Comment> comments = readComments();
        comments.add(comment);
        writeComments(comments);
        return comment;
    }

    public List<Comment> getCommentsByBlogId(Long blogId) {
        return readComments().stream()
                .filter(c -> c.getBlogId() != null && c.getBlogId().equals(blogId) && "APPROVED".equals(c.getStatus()))
                .sorted((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime()))
                .collect(Collectors.toList());
    }

    public List<Comment> getAllComments() {
        return readComments().stream()
                .sorted((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime()))
                .collect(Collectors.toList());
    }

    public boolean approveComment(Long id) {
        List<Comment> comments = readComments();
        for (Comment c : comments) {
            if (c.getId().equals(id)) { c.setStatus("APPROVED"); writeComments(comments); return true; }
        }
        return false;
    }

    public boolean rejectComment(Long id) {
        List<Comment> comments = readComments();
        for (Comment c : comments) {
            if (c.getId().equals(id)) { c.setStatus("REJECTED"); writeComments(comments); return true; }
        }
        return false;
    }

    public boolean deleteComment(Long id) {
        List<Comment> comments = readComments();
        boolean removed = comments.removeIf(c -> c.getId().equals(id));
        if (removed) writeComments(comments);
        return removed;
    }

    public long getPendingCount() {
        return readComments().stream().filter(c -> "PENDING".equals(c.getStatus())).count();
    }
}
