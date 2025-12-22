package be.kdg.platform.platformcorebackend.player.adapter.in.events.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.enums.PlayerSide;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.UpdatePlayerGameStatsPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event listener for updating player game statistics when game sessions finish.
 * <p>
 * Processes GameSessionFinishedEvent to track wins, losses, playtime,
 * and other statistics for human players.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameStatsEventListener {

    private static final String CLASS_NAME = GameStatsEventListener.class.getSimpleName();

    /// Ports
    private final LoadPlayerGameStatsPort loadPort;
    private final UpdatePlayerGameStatsPort updatePort;

    @EventListener
    @Transactional
    public void onGameSessionFinished(GameSessionFinishedEvent event) {
        log.info("[{}] Processing GameSessionFinishedEvent for match {} with {} total players (including AI)",
                CLASS_NAME, event.gameMatchId().id(), event.players().size());

        // Update stats only for human players
        long humanPlayerCount = event.players().stream()
                .filter(player -> player.type() == GameSessionPlayerType.HUMAN)
                .count();

        for (GameSessionPlayer player : event.players()) {
            if (player.type() == GameSessionPlayerType.HUMAN) {
                updatePlayerStats(event, player);
            } else {
                log.debug("[{}] Skipping stats update for AI player on side {}", CLASS_NAME, player.side());
            }
        }

        log.info("[{}] Successfully updated stats for {} human players in game {}",
                CLASS_NAME, humanPlayerCount, event.gameId().id());
    }

    private void updatePlayerStats(GameSessionFinishedEvent event, GameSessionPlayer player) {
        PlayerId playerId = player.playerId();

        // Load or create stats for this player-game combination
        PlayerGameStats stats = loadPort.loadByPlayerIdAndGameId(playerId, event.gameId())
                .orElseGet(() -> PlayerGameStats.create(playerId, event.gameId()));

        // Determine if player won / draw
        boolean playerWon = event.didPlayerWin(playerId);
        boolean wasDraw = event.isDraw();

        // Convert GameSessionSide to PlayerSide
        PlayerSide side = convertToPlayerSide(player.side());

        // Record the game session
        stats.recordGameSession(
                event.startedAt(),
                event.finishedAt(),
                playerWon,
                wasDraw,
                side,
                event.stats()
        );

        // Save updated stats
        updatePort.update(stats);

        log.debug("[{}] Updated stats for player {} in game {} (side: {}): {} games played, {} wins",
                CLASS_NAME, playerId.id(), event.gameId().id(), side, stats.getGamesPlayed(), stats.getWins());
    }


    /**
     * Converts GameSessionSide to PlayerSide.
     * This mapping allows us to track which side the player was on in their stats.
     */
    private PlayerSide convertToPlayerSide(GameSessionSide side) {
        return switch (side) {
            case P1 -> PlayerSide.PLAYER_1;
            case P2 -> PlayerSide.PLAYER_2;
        };
    }

}
