package be.kdg.platform.platformcorebackend.player.port.in.gameSession;


import be.kdg.platform.platformcorebackend.player.domain.valueObjects.CreateGameSessionResult;

public interface CreateGameSessionUseCase {
    CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command);
}
