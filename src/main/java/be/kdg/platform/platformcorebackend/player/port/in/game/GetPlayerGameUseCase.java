package be.kdg.platform.platformcorebackend.player.port.in.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case interface for get player game use operations.
 */
public interface GetPlayerGameUseCase {
    PlayerGameView getPlayerGame(PlayerId playerId, GameId gameId);
}
