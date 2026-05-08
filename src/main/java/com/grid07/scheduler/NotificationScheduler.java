package com.grid07.scheduler;

import com.grid07.config.RedisKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Set;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final RedisTemplate<String, String> redisTemplate;

    public NotificationScheduler(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Scheduled(cron = "0 */5 * * * *")
    public void sweepPendingNotifications() {
        log.info("=== Notification Sweeper Running ===");
        Set<String> keys = redisTemplate.keys(RedisKeys.PENDING_NOTIFS_PATTERN);
        if (keys == null || keys.isEmpty()) {
            log.info("No pending notifications.");
            return;
        }
        for (String key : keys) {
            List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
            if (messages == null || messages.isEmpty()) continue;
            redisTemplate.delete(key);
            int total = messages.size();
            String first = messages.get(0);
            if (total == 1) {
                log.info("Summarized Push Notification: {}", first);
            } else {
                log.info("Summarized Push Notification: {} and {} others interacted with your posts.", first, total - 1);
            }
        }
        log.info("=== Notification Sweeper Done ===");
    }
}
