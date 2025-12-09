package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Getter
public class PlayerGameStats {

    public static final String CLASS_NAME = PlayerGameStats.class.getName();

    private final PlayerId playerId;
    private final GameId gameId;

    private int gamesPlayed;
    private long totalPlaytimeSeconds;
    private int wins;
    private int losses;
    private int draws;
    private Instant lastPlayedAt;

    // Stores aggregated stats like average moves, average score, etc.
    // Key examples: "avgMoves", "avgScore", "totalMoves", "totalScore"
    private final Map<String, Double> aggregatedStats;

    private PlayerGameStats(PlayerId playerId, GameId gameId) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.gamesPlayed = 0;
        this.totalPlaytimeSeconds = 0L;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
        this.aggregatedStats = new HashMap<>();
    }

    public static PlayerGameStats create(PlayerId playerId, GameId gameId) {
        if (playerId == null) {
            throw new DomainException(CLASS_NAME + ": PlayerId cannot be null");
        }
        if (gameId == null) {
            throw new DomainException(CLASS_NAME + ": GameId cannot be null");
        }
        return new PlayerGameStats(playerId, gameId);
    }

    /**
     * Records a completed game session and updates aggregated statistics.
     *
     * @param startedAt When the game started
     * @param finishedAt When the game finished
     * @param playerWon Whether this player won the game
     * @param wasDraw Whether the game was a draw
     * @param gameStats Raw stats from the game (moves, score, etc.)
     */
    public void recordGameSession(
            Instant startedAt,
            Instant finishedAt,
            boolean playerWon,
            boolean wasDraw,
            Map<String, Object> gameStats
    ) {
        if (finishedAt == null) {
            throw new DomainException(CLASS_NAME + ": Cannot record game without finish time");
        }

        // Update counters
        this.gamesPlayed++;
        this.lastPlayedAt = finishedAt;

        // Update win/loss/draw
        if (wasDraw) {
            this.draws++;
        } else if (playerWon) {
            this.wins++;
        } else {
            this.losses++;
        }

        // Calculate and add playtime
        if (startedAt != null) {
            long sessionDuration = finishedAt.getEpochSecond() - startedAt.getEpochSecond();
            this.totalPlaytimeSeconds += Math.max(0, sessionDuration);
        }

        // Update aggregated stats from game-specific data
        if (gameStats != null && !gameStats.isEmpty()) {
            updateAggregatedStats(gameStats);
        }

        log.info("[{}] Recorded game session for player {} in game {}. Total games: {}",
                CLASS_NAME, playerId.id(), gameId.id(), gamesPlayed);
    }

    /**
     * Updates aggregated statistics using incremental averaging.
     * For each numeric stat, calculates the new average based on previous values.
     */
    private void updateAggregatedStats(Map<String, Object> newStats) {
        for (Map.Entry<String, Object> entry : newStats.entrySet()) {
            String statKey = entry.getKey();
            Object statValue = entry.getValue();

            // Only process numeric values
            if (statValue instanceof Number) {
                double newValue = ((Number) statValue).doubleValue();

                // Get previous average (or 0 if first time)
                double previousAvg = aggregatedStats.getOrDefault("avg" + capitalize(statKey), 0.0);

                // Calculate new average using incremental formula:
                // newAvg = ((previousAvg * (n-1)) + newValue) / n
                int n = this.gamesPlayed;
                double newAvg = ((previousAvg * (n - 1)) + newValue) / n;

                aggregatedStats.put("avg" + capitalize(statKey), newAvg);

                // Also track totals
                double previousTotal = aggregatedStats.getOrDefault("total" + capitalize(statKey), 0.0);
                aggregatedStats.put("total" + capitalize(statKey), previousTotal + newValue);

                log.debug("[{}] Updated stat '{}': avg={}, total={}",
                        CLASS_NAME, statKey, newAvg, previousTotal + newValue);
            }
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public double getWinRate() {
        if (gamesPlayed == 0) return 0.0;
        return (double) wins / gamesPlayed;
    }

    public double getAveragePlaytimeMinutes() {
        if (gamesPlayed == 0) return 0.0;
        return (double) totalPlaytimeSeconds / 60.0 / gamesPlayed;
    }

    public double getTotalPlaytimeHours() {
        return totalPlaytimeSeconds / 3600.0;
    }

    // For JPA reconstruction
    public PlayerGameStats(
            PlayerId playerId,
            GameId gameId,
            int gamesPlayed,
            long totalPlaytimeSeconds,
            int wins,
            int losses,
            int draws,
            Instant lastPlayedAt,
            Map<String, Double> aggregatedStats
    ) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.gamesPlayed = gamesPlayed;
        this.totalPlaytimeSeconds = totalPlaytimeSeconds;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
        this.lastPlayedAt = lastPlayedAt;
        this.aggregatedStats = aggregatedStats != null ? new HashMap<>(aggregatedStats) : new HashMap<>();
    }
}
