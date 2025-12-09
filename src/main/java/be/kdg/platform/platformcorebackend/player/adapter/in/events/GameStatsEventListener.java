package be.kdg.platform.platformcorebackend.player.adapter.in.events;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.UpdatePlayerGameStatsPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameStatsEventListener {

    private final LoadPlayerGameStatsPort loadPort;
    private final UpdatePlayerGameStatsPort updatePort;

    @EventListener
    @Transactional
    public void onGameSessionFinished(GameSessionFinishedEvent event) {
        log.info("Processing GameSessionFinishedEvent for match {} with {} players",
                event.gameMatchId().id(), event.playerIds().size());

        // Update stats for each player in the game session
        for (PlayerId playerId : event.playerIds()) {
            updatePlayerStats(event, playerId);
        }

        log.info("Successfully updated stats for {} players in game {}",
                event.playerIds().size(), event.gameId().id());
    }

    private void updatePlayerStats(GameSessionFinishedEvent event, PlayerId playerId) {
        // Load or create stats for this player-game combination
        PlayerGameStats stats = loadPort.loadByPlayerIdAndGameId(playerId, event.gameId())
                .orElseGet(() -> PlayerGameStats.create(playerId, event.gameId()));

        // Determine if player won
        boolean playerWon = event.didPlayerWin(playerId);
        boolean wasDraw = event.isDraw();

        // Record the game session
        stats.recordGameSession(
                event.startedAt(),
                event.finishedAt(),
                playerWon,
                wasDraw,
                event.stats()
        );

        // Save updated stats
        updatePort.update(stats);

        log.debug("Updated stats for player {} in game {}: {} games played, {} wins",
                playerId.id(), event.gameId().id(), stats.getGamesPlayed(), stats.getWins());
    }
}
