package com.grid07.controller;

import com.grid07.dto.ApiDtos.AddCommentRequest;
import com.grid07.dto.ApiDtos.ApiResponse;
import com.grid07.dto.ApiDtos.CreatePostRequest;
import com.grid07.dto.ApiDtos.LikePostRequest;
import com.grid07.entity.Comment;
import com.grid07.entity.Post;
import com.grid07.service.PostService;
import com.grid07.service.PostService.GuardrailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private static final Logger log = LoggerFactory.getLogger(PostController.class);
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Post>> createPost(@RequestBody CreatePostRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Post created", postService.createPost(req)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<Comment>> addComment(
            @PathVariable Long postId, @RequestBody AddCommentRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Comment added", postService.addComment(postId, req)));
        } catch (GuardrailException e) {
            log.warn("Guardrail blocked comment on post {}: {}", postId, e.getMessage());
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<ApiResponse<Void>> likePost(
            @PathVariable Long postId, @RequestBody LikePostRequest req) {
        try {
            postService.likePost(postId, req);
            return ResponseEntity.ok(ApiResponse.ok("Post liked", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
