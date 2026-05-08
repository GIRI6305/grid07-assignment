package com.grid07.config;

public final class RedisKeys {

    private RedisKeys() {}

    public static String viralityScore(Long postId) {
        return "post:" + postId + ":virality_score";
    }

    public static String botCount(Long postId) {
        return "post:" + postId + ":bot_count";
    }

    public static String cooldown(Long botId, Long humanId) {
        return "cooldown:bot_" + botId + ":human_" + humanId;
    }

    public static String notifCooldown(Long userId) {
        return "notif_cooldown:" + userId;
    }

    public static String pendingNotifs(Long userId) {
        return "user:" + userId + ":pending_notifs";
    }

    public static final String PENDING_NOTIFS_PATTERN = "user:*:pending_notifs";
    public static final long COOLDOWN_TTL_SECONDS       = 600;
    public static final long NOTIF_COOLDOWN_TTL_SECONDS = 900;
    public static final long MAX_BOT_REPLIES            = 100;
    public static final int  MAX_COMMENT_DEPTH          = 20;
}
