package be.kdg.platform.platformcorebackend.player.port.in.achievement;

import java.util.List;
import java.util.UUID;

/**
 * Command for upsert achievement catalog operations.
 */
public record UpsertAchievementCatalogCommand(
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
