package be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.CreateDirectGameSessionResult;

/**
 * Use case for creating a game session directly without going through the lobby system.
 * This is used for external ACL games that skip the lobby and launch immediately.
 */
public interface CreateDirectGameSessionUseCase {
    CreateDirectGameSessionResult createDirectGameSession(CreateDirectGameSessionCommand command);
}
