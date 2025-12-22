package be.kdg.platform.platformcorebackend.player.port.in.achievement.update;

import java.util.List;
import java.util.UUID;

/**
 * Command for update achievement catalog operations.
 */
public record UpdateAchievementCatalogCommand(
        UUID gameId,
        List<CatalogItem> achievements
) {
    public record CatalogItem(
            String achievementKey,
            String name,
            String description,
            String achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points
    ) {
    }
}
