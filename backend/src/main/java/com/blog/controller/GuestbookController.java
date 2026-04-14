package com.blog.controller;

import com.blog.model.Guestbook;
import com.blog.service.GuestbookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guestbook")
@CrossOrigin(origins = "*")
public class GuestbookController {
    private final GuestbookService guestbookService;
    public GuestbookController(GuestbookService guestbookService) { this.guestbookService = guestbookService; }

    @PostMapping public ResponseEntity<Guestbook> createMessage(@RequestBody Guestbook message) {
        return ResponseEntity.ok(guestbookService.createMessage(message));
    }
    @GetMapping("/public") public ResponseEntity<List<Guestbook>> getApprovedMessages() {
        return ResponseEntity.ok(guestbookService.getApprovedMessages());
    }
    @GetMapping public ResponseEntity<List<Guestbook>> getAllMessages() {
        return ResponseEntity.ok(guestbookService.getAllMessages());
    }
    @PutMapping("/{id}/approve") public ResponseEntity<?> approveMessage(@PathVariable Long id) {
        if (guestbookService.approveMessage(id)) return ResponseEntity.ok(Map.of("message", "留言已通过审核"));
        return ResponseEntity.notFound().build();
    }
    @DeleteMapping("/{id}") public ResponseEntity<?> deleteMessage(@PathVariable Long id) {
        if (guestbookService.deleteMessage(id)) return ResponseEntity.ok(Map.of("message", "留言已删除"));
        return ResponseEntity.notFound().build();
    }
}
