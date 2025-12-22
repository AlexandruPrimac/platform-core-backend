package be.kdg.platform.platformcorebackend.player.port.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

/**
 * Port interface for update game session operations.
 */
public interface UpdateGameSessionPort {
    void update(GameSession session);
}
