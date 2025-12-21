package be.kdg.platform.platformcorebackend.player.adapter.in.response.gameStats;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for player game stats operations.
 */
public record PlayerGameStatsResponse(
        UUID playerId,
        UUID gameId,
        int gamesPlayed,
        long totalPlaytimeSeconds,
        double totalPlaytimeHours,
        int wins,
        int losses,
        int draws,
        double winRate,
        double averagePlaytimeMinutes,
        Instant lastPlayedAt,
        Map<String, Double> aggregatedStats
) {
}
