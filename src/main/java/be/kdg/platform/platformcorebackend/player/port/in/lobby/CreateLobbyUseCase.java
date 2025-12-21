package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.UUID;

/**
 * Use case interface for create lobby use operations.
 */
public interface CreateLobbyUseCase {
    Lobby createLobby(GameId gameId, PlayerId playerId);
}
