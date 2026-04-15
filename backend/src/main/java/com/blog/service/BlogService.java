package com.blog.service;

import com.blog.model.Blog;
import com.blog.model.PageResponse;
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
public class BlogService {
    private static final String DATA_DIR = "data";
    private static final String BLOGS_FILE = "blogs.json";
    private static final String ID_FILE = "id_counter.txt";

    private final ObjectMapper objectMapper;
    private final Path dataDir;
    private final Path blogsFilePath;
    private final Path idFilePath;

    private AtomicLong idCounter;

    public BlogService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataDir = Paths.get(DATA_DIR);
        this.blogsFilePath = dataDir.resolve(BLOGS_FILE);
        this.idFilePath = dataDir.resolve(ID_FILE);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(dataDir);

            if (Files.exists(idFilePath)) {
                String content = Files.readString(idFilePath);
                idCounter = new AtomicLong(Long.parseLong(content));
            } else {
                idCounter = new AtomicLong(1);
            }

            if (!Files.exists(blogsFilePath)) {
                Files.writeString(blogsFilePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize blog storage", e);
        }
    }

    private void saveIdCounter() {
        try {
            Files.writeString(idFilePath, String.valueOf(idCounter.get()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save ID counter", e);
        }
    }

    private List<Blog> readBlogs() {
        try {
            if (!Files.exists(blogsFilePath)) {
                return new ArrayList<>();
            }
            String content = Files.readString(blogsFilePath);
            return objectMapper.readValue(content, new TypeReference<List<Blog>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read blogs", e);
        }
    }

    private void writeBlogs(List<Blog> blogs) {
        try {
            String content = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(blogs);
            Files.writeString(blogsFilePath, content);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write blogs", e);
        }
    }

    public List<Blog> getAllBlogs() {
        List<Blog> blogs = readBlogs();
        blogs.sort((b1, b2) -> b2.getCreateTime().compareTo(b1.getCreateTime()));
        return blogs;
    }

    public Blog getBlogById(Long id) {
        List<Blog> blogs = readBlogs();
        return blogs.stream()
                .filter(blog -> blog.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Blog createBlog(Blog blog) {
        blog.setId(idCounter.getAndIncrement());
        saveIdCounter();

        List<Blog> blogs = readBlogs();
        blogs.add(blog);
        writeBlogs(blogs);

        return blog;
    }

    public Blog updateBlog(Long id, Blog updatedBlog) {
        List<Blog> blogs = readBlogs();

        for (int i = 0; i < blogs.size(); i++) {
            if (blogs.get(i).getId().equals(id)) {
                Blog existing = blogs.get(i);
                existing.setTitle(updatedBlog.getTitle());
                existing.setContent(updatedBlog.getContent());
                existing.setAuthor(updatedBlog.getAuthor());
                existing.setStatus(updatedBlog.getStatus() != null ? updatedBlog.getStatus() : existing.getStatus());
                existing.setPublishTime(updatedBlog.getPublishTime());
                existing.setCategory(updatedBlog.getCategory());
                existing.setTags(updatedBlog.getTags());
                existing.setPinned(updatedBlog.isPinned());
                existing.setSummary(updatedBlog.getSummary());
                existing.setKeywords(updatedBlog.getKeywords());
                existing.setCoverImage(updatedBlog.getCoverImage());
                existing.setUpdateTime(java.time.LocalDateTime.now());
                blogs.set(i, existing);
                writeBlogs(blogs);
                return existing;
            }
        }

        return null;
    }

    public boolean deleteBlog(Long id) {
        List<Blog> blogs = readBlogs();
        boolean removed = blogs.removeIf(blog -> blog.getId().equals(id));

        if (removed) {
            writeBlogs(blogs);
        }

        return removed;
    }

    /**
     * 分页查询博客，支持关键词搜索
     */
    public PageResponse<Blog> getBlogsByPage(int page, int size, String keyword) {
        List<Blog> blogs = readBlogs();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            blogs = blogs.stream()
                    .filter(blog -> {
                        String title = blog.getTitle();
                        String content = blog.getContent();
                        String author = blog.getAuthor();
                        return (title != null && title.toLowerCase().contains(lowerKeyword)) ||
                               (content != null && content.toLowerCase().contains(lowerKeyword)) ||
                               (author != null && author.toLowerCase().contains(lowerKeyword));
                    })
                    .collect(Collectors.toList());
        }

        blogs.sort((b1, b2) -> {
            if (b1.isPinned() && !b2.isPinned()) return -1;
            if (!b1.isPinned() && b2.isPinned()) return 1;
            return b2.getCreateTime().compareTo(b1.getCreateTime());
        });

        long totalElements = blogs.size();

        int fromIndex = Math.min(page * size, blogs.size());
        int toIndex = Math.min(fromIndex + size, blogs.size());
        List<Blog> pageContent = blogs.subList(fromIndex, toIndex);

        return new PageResponse<>(pageContent, page, size, totalElements);
    }

    /**
     * 增加浏览量
     */
    public void incrementViewCount(Long id) {
        List<Blog> blogs = readBlogs();
        for (Blog blog : blogs) {
            if (blog.getId().equals(id)) {
                blog.setViewCount(blog.getViewCount() + 1);
                writeBlogs(blogs);
                break;
            }
        }
    }

    /**
     * 增加点赞数
     */
    public void incrementLikeCount(Long id) {
        List<Blog> blogs = readBlogs();
        for (Blog blog : blogs) {
            if (blog.getId().equals(id)) {
                blog.setLikeCount(blog.getLikeCount() + 1);
                writeBlogs(blogs);
                break;
            }
        }
    }

    /**
     * 获取统计数据
     */
    public java.util.Map<String, Object> getStatistics() {
        List<Blog> blogs = readBlogs();
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        stats.put("totalBlogs", blogs.size());
        stats.put("publishedBlogs", blogs.stream().filter(b -> "PUBLISHED".equals(b.getStatus())).count());
        stats.put("draftBlogs", blogs.stream().filter(b -> "DRAFT".equals(b.getStatus())).count());
        stats.put("totalViews", blogs.stream().mapToInt(Blog::getViewCount).sum());
        stats.put("totalLikes", blogs.stream().mapToInt(Blog::getLikeCount).sum());
        
        // 热门文章（按浏览量）
        List<Blog> popularBlogs = blogs.stream()
                .sorted((b1, b2) -> Integer.compare(b2.getViewCount(), b1.getViewCount()))
                .limit(5)
                .collect(Collectors.toList());
        stats.put("popularBlogs", popularBlogs);
        
        return stats;
    }

    /**
     * 按分类筛选
     */
    public List<Blog> getBlogsByCategory(String category) {
        List<Blog> blogs = readBlogs();
        return blogs.stream()
                .filter(blog -> category.equals(blog.getCategory()))
                .sorted((b1, b2) -> b2.getCreateTime().compareTo(b1.getCreateTime()))
                .collect(Collectors.toList());
    }

    /**
     * 按标签筛选
     */
    public List<Blog> getBlogsByTag(String tag) {
        List<Blog> blogs = readBlogs();
        return blogs.stream()
                .filter(blog -> blog.getTags() != null && blog.getTags().contains(tag))
                .sorted((b1, b2) -> b2.getCreateTime().compareTo(b1.getCreateTime()))
                .collect(Collectors.toList());
    }

    /**
     * 获取所有分类
     */
    public List<String> getAllCategories() {
        List<Blog> blogs = readBlogs();
        return blogs.stream()
                .map(Blog::getCategory)
                .filter(c -> c != null && !c.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取所有标签
     */
    public List<String> getAllTags() {
        List<Blog> blogs = readBlogs();
        return blogs.stream()
                .flatMap(blog -> blog.getTags() != null ? blog.getTags().stream() : java.util.stream.Stream.empty())
                .distinct()
                .collect(Collectors.toList());
    }
}
