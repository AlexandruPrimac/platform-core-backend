package be.kdg.platform.platformcorebackend.player.port.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;

import java.util.Optional;
import java.util.UUID;

/**
 * Port interface for load game session operations.
 */
public interface LoadGameSessionPort {
    Optional<GameSession> loadById(GameMatchId matchId);
}
