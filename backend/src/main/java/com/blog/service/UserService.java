package com.blog.service;

import com.blog.model.User;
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
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "users.json";
    private static final String USER_ID_FILE = "user_id_counter.txt";

    private final ObjectMapper objectMapper;
    private final Path dataDir;
    private final Path usersFilePath;
    private final Path userIdFilePath;

    private AtomicLong idCounter;

    public UserService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataDir = Paths.get(DATA_DIR);
        this.usersFilePath = dataDir.resolve(USERS_FILE);
        this.userIdFilePath = dataDir.resolve(USER_ID_FILE);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);

            if (Files.exists(userIdFilePath)) {
                String content = Files.readString(userIdFilePath);
                idCounter = new AtomicLong(Long.parseLong(content));
            } else {
                idCounter = new AtomicLong(1);
            }

            if (!Files.exists(usersFilePath)) {
                // 创建默认管理员账户
                List<User> defaultUsers = new ArrayList<>();
                User admin = new User();
                admin.setId(idCounter.getAndIncrement());
                admin.setUsername("admin");
                admin.setPassword(hashPassword("admin123"));
                admin.setEmail("admin@example.com");
                admin.setRole("ADMIN");
                defaultUsers.add(admin);
                writeUsers(defaultUsers);
                saveIdCounter();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize user storage", e);
        }
    }

    private void saveIdCounter() {
        try {
            Files.writeString(userIdFilePath, String.valueOf(idCounter.get()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save ID counter", e);
        }
    }

    private List<User> readUsers() {
        try {
            if (!Files.exists(usersFilePath)) {
                return new ArrayList<>();
            }
            String content = Files.readString(usersFilePath);
            return objectMapper.readValue(content, new TypeReference<List<User>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read users", e);
        }
    }

    private void writeUsers(List<User> users) {
        try {
            String content = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(users);
            Files.writeString(usersFilePath, content);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write users", e);
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public User createUser(User user) {
        List<User> users = readUsers();

        if (user.getUsername() != null && users.stream().anyMatch(u -> u.getUsername() != null && u.getUsername().equals(user.getUsername()))) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }

        user.setId(idCounter.getAndIncrement());
        if (user.getPassword() != null) {
            user.setPassword(hashPassword(user.getPassword()));
        }
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        saveIdCounter();

        users.add(user);
        writeUsers(users);

        User result = new User();
        result.setId(user.getId());
        result.setUsername(user.getUsername());
        result.setEmail(user.getEmail());
        result.setRole(user.getRole());
        result.setCreateTime(user.getCreateTime());
        result.setUpdateTime(user.getUpdateTime());
        return result;
    }

    public List<User> getAllUsers() {
        List<User> users = readUsers();
        // 返回不包含密码的用户列表
        return users.stream().map(user -> {
            User u = new User();
            u.setId(user.getId());
            u.setUsername(user.getUsername());
            u.setEmail(user.getEmail());
            u.setRole(user.getRole());
            u.setCreateTime(user.getCreateTime());
            u.setUpdateTime(user.getUpdateTime());
            return u;
        }).toList();
    }

    public User getUserById(Long id) {
        List<User> users = readUsers();
        return users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .map(user -> {
                    User u = new User();
                    u.setId(user.getId());
                    u.setUsername(user.getUsername());
                    u.setEmail(user.getEmail());
                    u.setRole(user.getRole());
                    u.setCreateTime(user.getCreateTime());
                    u.setUpdateTime(user.getUpdateTime());
                    return u;
                })
                .orElse(null);
    }

    public User updateUser(Long id, User updatedUser) {
        List<User> users = readUsers();

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                User existing = users.get(i);
                existing.setUsername(updatedUser.getUsername());
                existing.setEmail(updatedUser.getEmail());
                if (updatedUser.getRole() != null) {
                    existing.setRole(updatedUser.getRole());
                }
                // 如果提供了新密码，则更新
                if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                    existing.setPassword(hashPassword(updatedUser.getPassword()));
                }
                existing.setUpdateTime(java.time.LocalDateTime.now());
                users.set(i, existing);
                writeUsers(users);

                User result = new User();
                result.setId(existing.getId());
                result.setUsername(existing.getUsername());
                result.setEmail(existing.getEmail());
                result.setRole(existing.getRole());
                result.setCreateTime(existing.getCreateTime());
                result.setUpdateTime(existing.getUpdateTime());
                return result;
            }
        }

        return null;
    }

    public boolean deleteUser(Long id) {
        List<User> users = readUsers();
        boolean removed = users.removeIf(user -> user.getId().equals(id));

        if (removed) {
            writeUsers(users);
        }

        return removed;
    }

    public User authenticate(String username, String password) {
        List<User> users = readUsers();
        String hashedPassword = hashPassword(password);

        return users.stream()
                .filter(user -> user.getUsername().equals(username) && user.getPassword().equals(hashedPassword))
                .findFirst()
                .map(user -> {
                    User u = new User();
                    u.setId(user.getId());
                    u.setUsername(user.getUsername());
                    u.setEmail(user.getEmail());
                    u.setRole(user.getRole());
                    u.setCreateTime(user.getCreateTime());
                    u.setUpdateTime(user.getUpdateTime());
                    return u;
                })
                .orElse(null);
    }

    public User findByUsername(String username) {
        List<User> users = readUsers();
        return users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
}
