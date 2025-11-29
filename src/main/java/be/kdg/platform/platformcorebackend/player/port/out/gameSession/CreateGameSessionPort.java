package be.kdg.platform.platformcorebackend.player.port.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

public interface CreateGameSessionPort {
    void create(GameSession session);
}
