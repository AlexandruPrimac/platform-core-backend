package be.kdg.platform.platformcorebackend.player.port.in.playerAchievments;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;

/**
 * Use case interface for get player achievements use operations.
 */
public interface GetPlayerAchievementsUseCase {
    List<GetPlayerAchievementsCommand> getAll(PlayerId playerId, GameId gameId);
}