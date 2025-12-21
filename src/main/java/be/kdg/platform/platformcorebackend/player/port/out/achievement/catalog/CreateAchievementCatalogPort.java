package be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.update.UpdateAchievementCatalogCommand;

import java.util.List;

/**
 * Port interface for create achievement catalog operations.
 */
public interface CreateAchievementCatalogPort {
    AchievementCatalog create(AchievementCatalog achievementCatalog);

    List<AchievementCatalog> upsert(UpdateAchievementCatalogCommand command);
}
