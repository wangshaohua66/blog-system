package com.blog.controller;

import com.blog.model.LoginRequest;
import com.blog.model.LoginResponse;
import com.blog.model.User;
import com.blog.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "用户名不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "密码不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        User user = userService.authenticate(request.getUsername(), request.getPassword());

        if (user != null) {
            // 生成简单的token（实际项目中应使用JWT）
            String token = generateToken(user.getUsername());

            LoginResponse response = new LoginResponse(token, user);
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "用户名不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "密码不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.ok(createdUser);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    private String generateToken(String username) {
        // 简单的token生成，实际项目应使用JWT
        String data = username + ":" + UUID.randomUUID().toString();
        return Base64.getEncoder().encodeToString(data.getBytes());
    }
}
