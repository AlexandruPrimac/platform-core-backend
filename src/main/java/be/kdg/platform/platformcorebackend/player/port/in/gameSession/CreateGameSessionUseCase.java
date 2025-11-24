package be.kdg.platform.platformcorebackend.player.port.in.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

public interface CreateGameSessionUseCase {
    GameSession CreateGameSession(CreateGameSessionCommand command);
}
