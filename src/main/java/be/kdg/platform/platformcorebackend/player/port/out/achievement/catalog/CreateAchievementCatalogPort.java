package be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UpsertAchievementCatalogCommand;

import java.util.List;

/**
 * Port interface for create achievement catalog operations.
 */
public interface CreateAchievementCatalogPort {
    AchievementCatalog create(AchievementCatalog achievementCatalog);

    List<AchievementCatalog> upsert(UpsertAchievementCatalogCommand command);
}
