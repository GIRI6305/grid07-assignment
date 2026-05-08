package com.grid07.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "post_id", nullable = false)
    private Long postId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_type", nullable = false)
    private Post.AuthorType authorType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "depth_level", nullable = false)
    private int depthLevel;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Comment() {}

    public Comment(Long id, Long postId, Long authorId, Post.AuthorType authorType, String content, int depthLevel) {
        this.id = id;
        this.postId = postId;
        this.authorId = authorId;
        this.authorType = authorType;
        this.content = content;
        this.depthLevel = depthLevel;
    }

    public static CommentBuilder builder() { return new CommentBuilder(); }

    public Long getId() { return id; }
    public Long getPostId() { return postId; }
    public Long getAuthorId() { return authorId; }
    public Post.AuthorType getAuthorType() { return authorType; }
    public String getContent() { return content; }
    public int getDepthLevel() { return depthLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setId(Long id) { this.id = id; }
    public void setPostId(Long postId) { this.postId = postId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public void setAuthorType(Post.AuthorType authorType) { this.authorType = authorType; }
    public void setContent(String content) { this.content = content; }
    public void setDepthLevel(int depthLevel) { this.depthLevel = depthLevel; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static class CommentBuilder {
        private Long id;
        private Long postId;
        private Long authorId;
        private Post.AuthorType authorType;
        private String content;
        private int depthLevel;
        public CommentBuilder id(Long id) { this.id = id; return this; }
        public CommentBuilder postId(Long postId) { this.postId = postId; return this; }
        public CommentBuilder authorId(Long authorId) { this.authorId = authorId; return this; }
        public CommentBuilder authorType(Post.AuthorType authorType) { this.authorType = authorType; return this; }
        public CommentBuilder content(String content) { this.content = content; return this; }
        public CommentBuilder depthLevel(int depthLevel) { this.depthLevel = depthLevel; return this; }
        public Comment build() { return new Comment(id, postId, authorId, authorType, content, depthLevel); }
    }
}
