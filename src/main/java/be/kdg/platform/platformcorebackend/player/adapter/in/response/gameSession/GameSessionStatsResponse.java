package be.kdg.platform.platformcorebackend.player.adapter.in.response.gameSession;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for game session stats operations.
 */
public record GameSessionStatsResponse(
        UUID matchId,
        UUID gameId,
        String status,
        String outcome,
        Map<String, Object> stats,
        Map<String, Object> winner,
        List<Map<String, Object>> achievements
) {
}
