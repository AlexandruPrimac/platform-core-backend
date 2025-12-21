package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.PlayerGameStatsMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.gameStats.PlayerGameStatsResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameStats.GetPlayerGameStatsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for exposing player game statistics.
 *
 * <p>Provides endpoints to query aggregated statistics for players,
 * including games played, playtime, win/loss records, and game-specific
 * averages (e.g., average moves, scores).</p>
 *
 * <p>Statistics are automatically tracked via event listeners that
 * process {@link be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent}.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/players/{playerId}/stats")
@RequiredArgsConstructor
public class PlayerGameStatsController {

    private static final String CLASS_NAME = PlayerGameStatsController.class.getSimpleName();

    /// UseCases
    private final GetPlayerGameStatsUseCase getStatsUseCase;

    /// Mappers
    private final PlayerGameStatsMapper mapper;

    /**
     * Retrieves all game statistics for a player.
     *
     * <p>Returns statistics for each game the player has played,
     * including playtime, games played, and win/loss records.</p>
     *
     * @param playerId The player UUID
     * @return List of game statistics
     */
    @GetMapping
    public List<PlayerGameStatsResponse> getAllStats(@PathVariable UUID playerId) {
        log.debug("[{}] GET /api/players/{}/stats", CLASS_NAME, playerId);

        List<PlayerGameStats> stats = getStatsUseCase.getAllStats(new PlayerId(playerId));
        return mapper.toResponseList(stats);
    }

    /**
     * Retrieves game statistics ordered by most played games.
     *
     * <p>Returns statistics sorted by the number of games played descending,
     * useful for identifying the player's most frequently played games.</p>
     *
     * @param playerId The player UUID
     * @return List of game statistics ordered by games played
     */
    @GetMapping("/most-played")
    public List<PlayerGameStatsResponse> getStatsByMostPlayed(@PathVariable UUID playerId) {
        log.debug("[{}] GET /api/players/{}/stats/most-played", CLASS_NAME, playerId);

        List<PlayerGameStats> stats = getStatsUseCase.getStatsByMostPlayed(new PlayerId(playerId));
        return mapper.toResponseList(stats);
    }

    /**
     * Retrieves game statistics ordered by total playtime.
     *
     * <p>Returns statistics sorted by total playtime descending,
     * useful for identifying the games the player has spent the most time on.</p>
     *
     * @param playerId The player UUID
     * @return List of game statistics ordered by total playtime
     */
    @GetMapping("/most-playtime")
    public List<PlayerGameStatsResponse> getStatsByMostPlaytime(@PathVariable UUID playerId) {
        log.debug("[{}] GET /api/players/{}/stats/most-playtime", CLASS_NAME, playerId);

        List<PlayerGameStats> stats = getStatsUseCase.getStatsByMostPlaytime(new PlayerId(playerId));
        return mapper.toResponseList(stats);
    }
}
