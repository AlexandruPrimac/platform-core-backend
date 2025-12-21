package be.kdg.platform.platformcorebackend.player.port.in.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

import java.util.UUID;

/**
 * Use case interface for get game session stats use operations.
 */
public interface GetGameSessionStatsUseCase {
    /**
     * Get game session statistics by match ID.
     *
     * @param matchId The match ID
     * @return The game session with stats
     */
    GameSession getStats(UUID matchId);
}
