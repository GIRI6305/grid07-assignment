package com.grid07.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_type", nullable = false)
    private AuthorType authorType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Post() {}

    public Post(Long id, Long authorId, AuthorType authorType, String content) {
        this.id = id;
        this.authorId = authorId;
        this.authorType = authorType;
        this.content = content;
    }

    public static PostBuilder builder() { return new PostBuilder(); }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public AuthorType getAuthorType() { return authorType; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setId(Long id) { this.id = id; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public void setAuthorType(AuthorType authorType) { this.authorType = authorType; }
    public void setContent(String content) { this.content = content; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public enum AuthorType { USER, BOT }

    public static class PostBuilder {
        private Long id;
        private Long authorId;
        private AuthorType authorType;
        private String content;
        public PostBuilder id(Long id) { this.id = id; return this; }
        public PostBuilder authorId(Long authorId) { this.authorId = authorId; return this; }
        public PostBuilder authorType(AuthorType authorType) { this.authorType = authorType; return this; }
        public PostBuilder content(String content) { this.content = content; return this; }
        public Post build() { return new Post(id, authorId, authorType, content); }
    }
}
