package be.kdg.platform.platformcorebackend.player.adapter.in.response.achievements;

import java.time.Instant;

/**
 * Response DTO for player achievement operations.
 */
public record PlayerAchievementResponse(
        String achievementKey,
        String name,
        String description,
        String iconUrl,
        Integer points,
        boolean unlocked,
        Integer currentProgress,
        Integer targetValue,
        Instant completedAt
) {
}
