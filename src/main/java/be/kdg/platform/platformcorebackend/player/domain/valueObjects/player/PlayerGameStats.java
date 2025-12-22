package be.kdg.platform.platformcorebackend.player.domain.valueObjects.player;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.PlayerSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Domain class for player game stats.
 * <p>
 * Pure data holder (wins, losses, scores, etc.)
 * <p>
 * No lifecycle or identity
 */
@Slf4j
@Getter
public class PlayerGameStats {


    private static final String CLASS_NAME = PlayerGameStats.class.getSimpleName();

    private final PlayerId playerId;
    private final GameId gameId;

    private int gamesPlayed;
    private long totalPlaytimeSeconds;
    private int wins;
    private int losses;
    private int draws;
    private Instant lastPlayedAt;

    /// Stores aggregated stats like average moves, average score, etc.
    /// Key examples: "avgMoves", "avgScore", "totalMoves", "totalScore"
    private final Map<String, Double> aggregatedStats;

    private static final Pattern PLAYER_STAT_KEY_PATTERN = Pattern.compile("player_(\\d+)_(.+)");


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
     * @param startedAt  When the game started
     * @param finishedAt When the game finished
     * @param playerWon  Whether this player won the game
     * @param wasDraw    Whether the game was a draw
     * @param gameStats  Raw stats from the game (moves, score, etc.)
     */
    public void recordGameSession(
            Instant startedAt,
            Instant finishedAt,
            boolean playerWon,
            boolean wasDraw,
            PlayerSide playerSide,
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
            updateAggregatedStats(gameStats, playerSide);
        }

        log.info("[{}] Recorded game session for player {} in game {}. Total games: {}",
                CLASS_NAME, playerId.id(), gameId.id(), gamesPlayed);
    }


    private void updateAggregatedStats(Map<String, Object> newStats, PlayerSide playerSide) {
        boolean isPlayer1 = playerSide == PlayerSide.PLAYER_1;

        for (Map.Entry<String, Object> entry : newStats.entrySet()) {
            String statKey = entry.getKey();
            Object statValue = entry.getValue();

            String normalizedKey = statKey;
            Matcher matcher = PLAYER_STAT_KEY_PATTERN.matcher(statKey);

            if (matcher.matches()) {
                String playerIndex = matcher.group(1);
                String baseName = matcher.group(2);

                boolean keyIsPlayer1 = "1".equals(playerIndex);

                if (keyIsPlayer1 != isPlayer1) {
                    continue;
                }

                normalizedKey = "player_" + baseName;
            }

            // Only process numeric values
            if (statValue instanceof Number) {
                double newValue = ((Number) statValue).doubleValue();

                String avgKey = "avg" + capitalize(normalizedKey);
                String totalKey = "total" + capitalize(normalizedKey);

                // Get previous average (or 0 if first time)
                double previousAvg = aggregatedStats.getOrDefault(avgKey, 0.0);

                // newAvg = ((previousAvg * (n-1)) + newValue) / n
                int n = this.gamesPlayed;
                double newAvg = ((previousAvg * (n - 1)) + newValue) / n;

                aggregatedStats.put(avgKey, newAvg);

                // Track totals
                double previousTotal = aggregatedStats.getOrDefault(totalKey, 0.0);
                double newTotal = previousTotal + newValue;
                aggregatedStats.put(totalKey, newTotal);

                log.debug("[{}] Updated stat '{}'(normalized from '{}'): avg={}, total={}",
                        CLASS_NAME, normalizedKey, statKey, newAvg, newTotal);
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
