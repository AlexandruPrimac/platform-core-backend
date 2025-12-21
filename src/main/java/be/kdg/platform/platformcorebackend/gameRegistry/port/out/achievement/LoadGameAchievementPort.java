package be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.Optional;

/**
 * Port interface for load game achievement operations.
 */
public interface LoadGameAchievementPort {

    Optional<GameAchievement> loadByGameIdAndKey(GameId gameId, String achievementKey);
}

