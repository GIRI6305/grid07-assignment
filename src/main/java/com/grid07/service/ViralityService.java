package com.grid07.service;

import com.grid07.config.RedisKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ViralityService {

    private static final Logger log = LoggerFactory.getLogger(ViralityService.class);
    private final RedisTemplate<String, String> redisTemplate;

    public ViralityService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void addBotReplyScore(Long postId) { increment(postId, 1); }
    public void addHumanLikeScore(Long postId) { increment(postId, 20); }
    public void addHumanCommentScore(Long postId) { increment(postId, 50); }

    private void increment(Long postId, long points) {
        Long score = redisTemplate.opsForValue().increment(RedisKeys.viralityScore(postId), points);
        log.info("Post {} virality score is now {}", postId, score);
    }

    public Long getScore(Long postId) {
        String val = redisTemplate.opsForValue().get(RedisKeys.viralityScore(postId));
        return val == null ? 0L : Long.parseLong(val);
    }
}
