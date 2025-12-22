package be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSession;


import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.CreateGameSessionResult;

/**
 * Use case interface for create game session use operations.
 */
public interface CreateGameSessionUseCase {
    CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command);
}
