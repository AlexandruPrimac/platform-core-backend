package be.kdg.platform.platformcorebackend.player.domain.events;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Domain event published when a game session is finished.
 * Used to trigger statistics tracking and other post-game processing.
 * Includes full player information to support both Player vs Player and Player vs AI games.
 */
public record GameSessionFinishedEvent(
        GameMatchId gameMatchId,
        GameId gameId,
        List<GameSessionPlayer> players,
        PlayerId winnerId, // null for draws or AI wins
        String outcome, // "WIN", "DRAW", etc.
        Instant startedAt,
        Instant finishedAt,
        Map<String, Object> stats
) {
    public boolean isDraw() {
        return "DRAW".equalsIgnoreCase(outcome);
    }

    public boolean didPlayerWin(PlayerId playerId) {
        return winnerId != null && winnerId.equals(playerId);
    }
}
