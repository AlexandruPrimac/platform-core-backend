package be.kdg.platform.platformcorebackend.player.port.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

/**
 * Port interface for create game session operations.
 */
public interface CreateGameSessionPort {
    void create(GameSession session);
}
