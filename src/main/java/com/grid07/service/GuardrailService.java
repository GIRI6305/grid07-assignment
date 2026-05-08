package com.grid07.service;

import com.grid07.config.RedisKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class GuardrailService {

    private static final Logger log = LoggerFactory.getLogger(GuardrailService.class);
    private final RedisTemplate<String, String> redisTemplate;

    public GuardrailService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String checkBotCommentAllowed(Long postId, Long botId, Long humanId, int depthLevel) {
        if (depthLevel > RedisKeys.MAX_COMMENT_DEPTH) {
            return "Depth " + depthLevel + " exceeds max of " + RedisKeys.MAX_COMMENT_DEPTH;
        }

        String cooldownKey = RedisKeys.cooldown(botId, humanId);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey))) {
            return "Bot " + botId + " is in cooldown for human " + humanId;
        }

        Long newCount = redisTemplate.opsForValue().increment(RedisKeys.botCount(postId));

        if (newCount == null) {
            return "Redis error: could not increment counter";
        }

        if (newCount > RedisKeys.MAX_BOT_REPLIES) {
            redisTemplate.opsForValue().decrement(RedisKeys.botCount(postId));
            log.warn("Horizontal cap hit on post {}. Attempted count: {}", postId, newCount);
            return "Post " + postId + " has reached the 100 bot reply limit";
        }

        redisTemplate.opsForValue().set(cooldownKey, "1", Duration.ofSeconds(RedisKeys.COOLDOWN_TTL_SECONDS));
        log.info("Bot {} cleared all guardrails for post {}. Count: {}", botId, postId, newCount);
        return null;
    }
}
