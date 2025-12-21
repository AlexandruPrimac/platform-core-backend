package be.kdg.platform.platformcorebackend.player.port.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for load player achievement operations.
 */
public interface LoadPlayerAchievementPort {
    Optional<PlayerAchievement> loadPlayerAchievement(PlayerId playerId, GameId gameId, String achievementKey);

    List<PlayerAchievement> loadPlayerAchievementsForGame(PlayerId playerId, GameId gameId);
}
