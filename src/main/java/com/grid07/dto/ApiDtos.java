package com.grid07.dto;

import com.grid07.entity.Post;

public class ApiDtos {

    public static class CreatePostRequest {
        private Long authorId;
        private Post.AuthorType authorType;
        private String content;
        public Long getAuthorId() { return authorId; }
        public Post.AuthorType getAuthorType() { return authorType; }
        public String getContent() { return content; }
        public void setAuthorId(Long authorId) { this.authorId = authorId; }
        public void setAuthorType(Post.AuthorType authorType) { this.authorType = authorType; }
        public void setContent(String content) { this.content = content; }
    }

    public static class AddCommentRequest {
        private Long authorId;
        private Post.AuthorType authorType;
        private String content;
        private int depthLevel;
        private Long humanId;
        public Long getAuthorId() { return authorId; }
        public Post.AuthorType getAuthorType() { return authorType; }
        public String getContent() { return content; }
        public int getDepthLevel() { return depthLevel; }
        public Long getHumanId() { return humanId; }
        public void setAuthorId(Long authorId) { this.authorId = authorId; }
        public void setAuthorType(Post.AuthorType authorType) { this.authorType = authorType; }
        public void setContent(String content) { this.content = content; }
        public void setDepthLevel(int depthLevel) { this.depthLevel = depthLevel; }
        public void setHumanId(Long humanId) { this.humanId = humanId; }
    }

    public static class LikePostRequest {
        private Long userId;
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }

    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
        public void setSuccess(boolean success) { this.success = success; }
        public void setMessage(String message) { this.message = message; }
        public void setData(T data) { this.data = data; }

        public static <T> ApiResponse<T> ok(String message, T data) {
            ApiResponse<T> r = new ApiResponse<>();
            r.success = true;
            r.message = message;
            r.data = data;
            return r;
        }

        public static <T> ApiResponse<T> error(String message) {
            ApiResponse<T> r = new ApiResponse<>();
            r.success = false;
            r.message = message;
            return r;
        }
    }
}
