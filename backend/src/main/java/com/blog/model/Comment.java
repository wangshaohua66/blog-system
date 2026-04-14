package com.blog.model;

import java.time.LocalDateTime;

public class Comment {
    private Long id;
    private Long blogId; // 关联的文章ID
    private String authorName; // 评论者姓名
    private String authorEmail; // 评论者邮箱
    private String content; // 评论内容
    private Long parentId; // 父评论ID（用于回复）
    private String status; // PENDING, APPROVED, REJECTED
    private LocalDateTime createTime;

    public Comment() {
        this.status = "PENDING";
        this.createTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBlogId() { return blogId; }
    public void setBlogId(Long blogId) { this.blogId = blogId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorEmail() { return authorEmail; }
    public void setAuthorEmail(String authorEmail) { this.authorEmail = authorEmail; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
