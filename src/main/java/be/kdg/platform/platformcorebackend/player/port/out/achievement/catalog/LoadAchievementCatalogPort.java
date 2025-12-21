package be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for load achievement catalog operations.
 */
public interface LoadAchievementCatalogPort {
    Optional<AchievementCatalog> loadAchievement(GameId gameId, String achievementKey);

    List<AchievementCatalog> loadAchievementsForGame(GameId gameId);
}
