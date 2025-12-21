package be.kdg.platform.platformcorebackend.player.port.in.achievement.update;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case for updating progress on a CUMULATIVE achievement.
 */
public interface UpdateAchievementProgressUseCase {
    void updateProgress(GameId gameId, String achievementKey, PlayerId playerId, int progress);
}
