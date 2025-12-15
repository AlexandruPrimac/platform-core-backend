package be.kdg.platform.platformcorebackend.player.port.in.achievement;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case for unlocking a BINARY achievement for a player.
 */
public interface UnlockAchievementUseCase {
    void unlockAchievement(GameId gameId, String achievementKey, PlayerId playerId);
}
