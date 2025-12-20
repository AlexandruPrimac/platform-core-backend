package be.kdg.platform.platformcorebackend.player.port.in.playerAchievments;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;

public interface GetPlayerAchievementsUseCase {
    List<GetPlayerAchievementsCommand> getAll(PlayerId playerId, GameId gameId);
}