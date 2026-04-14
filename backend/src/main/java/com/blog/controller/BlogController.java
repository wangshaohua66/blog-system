package com.blog.controller;

import com.blog.model.Blog;
import com.blog.model.PageResponse;
import com.blog.service.BlogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blogs")
@CrossOrigin(origins = "*")
public class BlogController {

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @GetMapping
    public ResponseEntity<List<Blog>> getAllBlogs() {
        return ResponseEntity.ok(blogService.getAllBlogs());
    }

    // 所有具体路径必须在{id}之前定义
    @GetMapping("/page")
    public ResponseEntity<PageResponse<Blog>> getBlogsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(blogService.getBlogsByPage(page, size, keyword));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(blogService.getStatistics());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(blogService.getAllCategories());
    }

    @GetMapping("/tags")
    public ResponseEntity<List<String>> getAllTags() {
        return ResponseEntity.ok(blogService.getAllTags());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Blog>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(blogService.getBlogsByCategory(category));
    }

    @GetMapping("/tag/{tag}")
    public ResponseEntity<List<Blog>> getByTag(@PathVariable String tag) {
        return ResponseEntity.ok(blogService.getBlogsByTag(tag));
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<?> incrementView(@PathVariable Long id) {
        blogService.incrementViewCount(id);
        return ResponseEntity.ok(Map.of("message", "浏览量已增加"));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> incrementLike(@PathVariable Long id) {
        blogService.incrementLikeCount(id);
        return ResponseEntity.ok(Map.of("message", "点赞数已增加"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBlogById(@PathVariable Long id) {
        Blog blog = blogService.getBlogById(id);
        if (blog != null) {
            return ResponseEntity.ok(blog);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Blog> createBlog(@RequestBody Blog blog) {
        return ResponseEntity.ok(blogService.createBlog(blog));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBlog(@PathVariable Long id, @RequestBody Blog blog) {
        Blog updatedBlog = blogService.updateBlog(id, blog);
        if (updatedBlog != null) {
            return ResponseEntity.ok(updatedBlog);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBlog(@PathVariable Long id) {
        if (blogService.deleteBlog(id)) {
            return ResponseEntity.ok(Map.of("message", "Blog deleted successfully"));
        }
        return ResponseEntity.notFound().build();
    }
}
