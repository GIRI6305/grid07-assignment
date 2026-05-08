package com.grid07.service;

import com.grid07.dto.ApiDtos.AddCommentRequest;
import com.grid07.dto.ApiDtos.CreatePostRequest;
import com.grid07.dto.ApiDtos.LikePostRequest;
import com.grid07.entity.Bot;
import com.grid07.entity.Comment;
import com.grid07.entity.Post;
import com.grid07.repository.BotRepository;
import com.grid07.repository.CommentRepository;
import com.grid07.repository.PostRepository;
import com.grid07.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    public PostService(PostRepository postRepository, CommentRepository commentRepository,
                       UserRepository userRepository, BotRepository botRepository,
                       GuardrailService guardrailService, ViralityService viralityService,
                       NotificationService notificationService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.botRepository = botRepository;
        this.guardrailService = guardrailService;
        this.viralityService = viralityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Post createPost(CreatePostRequest req) {
        if (req.getAuthorType() == Post.AuthorType.BOT) {
            botRepository.findById(req.getAuthorId())
                .orElseThrow(() -> new IllegalArgumentException("Bot not found: " + req.getAuthorId()));
        } else {
            userRepository.findById(req.getAuthorId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + req.getAuthorId()));
        }
        Post post = Post.builder()
            .authorId(req.getAuthorId())
            .authorType(req.getAuthorType())
            .content(req.getContent())
            .build();
        return postRepository.save(post);
    }

    @Transactional
    public Comment addComment(Long postId, AddCommentRequest req) {
        postRepository.findById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post not found: " + postId));

        if (req.getAuthorType() == Post.AuthorType.BOT) {
            if (req.getHumanId() == null) {
                throw new IllegalArgumentException("humanId is required for bot comments");
            }
            String rejection = guardrailService.checkBotCommentAllowed(
                postId, req.getAuthorId(), req.getHumanId(), req.getDepthLevel());
            if (rejection != null) {
                throw new GuardrailException(rejection);
            }
            Comment saved = commentRepository.save(buildComment(postId, req));
            viralityService.addBotReplyScore(postId);
            Bot bot = botRepository.findById(req.getAuthorId()).orElseThrow();
            notificationService.handleBotInteractionNotification(req.getHumanId(), bot.getName());
            return saved;
        } else {
            Comment saved = commentRepository.save(buildComment(postId, req));
            viralityService.addHumanCommentScore(postId);
            return saved;
        }
    }

    @Transactional
    public void likePost(Long postId, LikePostRequest req) {
        postRepository.findById(postId)
            .orElseThrow(() -> new IllegalArgumentException("Post not found: " + postId));
        userRepository.findById(req.getUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + req.getUserId()));
        viralityService.addHumanLikeScore(postId);
        log.info("User {} liked post {}", req.getUserId(), postId);
    }

    private Comment buildComment(Long postId, AddCommentRequest req) {
        return Comment.builder()
            .postId(postId)
            .authorId(req.getAuthorId())
            .authorType(req.getAuthorType())
            .content(req.getContent())
            .depthLevel(req.getDepthLevel())
            .build();
    }

    public static class GuardrailException extends RuntimeException {
        public GuardrailException(String message) { super(message); }
    }
}
