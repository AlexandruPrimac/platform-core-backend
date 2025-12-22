package be.kdg.platform.platformcorebackend.player.port.in.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;

/**
 * Use case interface for get player game stats use operations.
 */
public interface GetPlayerGameStatsUseCase {

    /**
     * Get all game statistics for a player.
     *
     * @param playerId The player ID
     * @return List of stats for each game the player has played
     */
    List<PlayerGameStats> getAllStats(PlayerId playerId);

    /**
     * Get statistics for a player ordered by most played games (games played count).
     *
     * @param playerId The player ID
     * @return List of stats ordered by games played descending
     */
    List<PlayerGameStats> getStatsByMostPlayed(PlayerId playerId);

    /**
     * Get statistics for a player ordered by most playtime.
     *
     * @param playerId The player ID
     * @return List of stats ordered by total playtime descending
     */
    List<PlayerGameStats> getStatsByMostPlaytime(PlayerId playerId);
}
