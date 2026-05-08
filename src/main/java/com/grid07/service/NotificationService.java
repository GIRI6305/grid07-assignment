package com.grid07.service;

import com.grid07.config.RedisKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final RedisTemplate<String, String> redisTemplate;

    public NotificationService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void handleBotInteractionNotification(Long userId, String botName) {
        String message = "Bot " + botName + " replied to your post";
        String cooldownKey = RedisKeys.notifCooldown(userId);

        if (Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey))) {
            redisTemplate.opsForList().rightPush(RedisKeys.pendingNotifs(userId), message);
            log.info("Queued notification for user {}: {}", userId, message);
        } else {
            log.info("Push Notification Sent to User {}: {}", userId, message);
            redisTemplate.opsForValue().set(cooldownKey, "1", Duration.ofSeconds(RedisKeys.NOTIF_COOLDOWN_TTL_SECONDS));
        }
    }
}
