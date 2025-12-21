package be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

/**
 * Record representing create game session result.
 */
public record CreateGameSessionResult(
        GameSession session,
        LobbyEvent lobbyEvent
) {
}
