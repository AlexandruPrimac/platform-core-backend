package be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for finish game session operations.
 */
public record FinishGameSessionRequest(
        String outcome,
        String winnerPlayerId,
        Map<String, Object> stats,
        String status,
        Map<String, Object> winner,
        List<Map<String, Object>> achievements
) {
}

