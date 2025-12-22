package be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;
import java.util.Map;

/**
 * Record representing game session result.
 */
public record GameSessionResult(
        PlayerId winnerPlayerId,
        Map<String, Object> stats,
        String outcome,
        String status,
        Map<String, Object> winner,
        List<Map<String, Object>> achievements
) {
}

