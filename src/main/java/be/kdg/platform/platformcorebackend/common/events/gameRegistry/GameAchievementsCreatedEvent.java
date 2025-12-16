package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event fired when a game's achievements are created/registered.
 * This event is consumed by the Player bounded context to populate achievement_catalog.
 */
public record GameAchievementsCreatedEvent(
        UUID gameId,
        List<AchievementCreatedItem> achievements,
        Instant occurredAt
) {
    public record AchievementCreatedItem(
            String achievementKey,
            String name,
            String description,
            String achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points
    ) { }
}
