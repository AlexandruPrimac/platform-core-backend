package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Domain class for game session.
 * <p>
 * Represents a single match/session
 * <p>
 * Has its own lifecycle and identity
 * <p>
 * Contains session-specific logic, results, and players
 */
@Slf4j
@Getter
public class GameSession {

    private static final String CLASS_NAME = GameSession.class.getSimpleName();

    private final GameMatchId gameMatchId;
    private final GameId gameId;
    private final List<GameSessionPlayer> players;
    private final GameSessionMode gameSessionMode;

    private GameSessionState state;
    private final Instant createdAt;
    private Instant startedAt;
    private Instant finishedAt;

    private final String callbackUrl;
    private GameSessionResult result;
    private String errorMessage;

    private GameSession(
            GameMatchId gameMatchId,
            GameId gameId,
            List<GameSessionPlayer> players,
            GameSessionMode mode,
            String callbackUrl
    ) {
        this.gameMatchId = gameMatchId;
        this.gameId = gameId;
        this.players = players;
        this.gameSessionMode = mode;
        this.callbackUrl = callbackUrl;
        this.createdAt = Instant.now();
        this.state = GameSessionState.CREATED;
    }

    public static GameSession create(
            GameMatchId gameMatchId,
            GameId gameId,
            List<GameSessionPlayer> players,
            GameSessionMode mode,
            String callbackUrl
    ) {
        if (players == null || players.isEmpty()) {
            throw new DomainException(CLASS_NAME + ": GameSession must have at least one player.");
        }

        return new GameSession(gameMatchId, gameId, players, mode, callbackUrl);
    }


    public void start() {
        if (state != GameSessionState.CREATED) {
            throw new DomainException(CLASS_NAME + ": Cannot start GameSession from state " + state);
        }

        this.state = GameSessionState.STARTED;
        this.startedAt = Instant.now();
    }

    public void updatePlayerUrl(PlayerId playerId, String playerUrl) {
        for (int i = 0; i < players.size(); i++) {
            GameSessionPlayer player = players.get(i);
            if (player.playerId() != null && player.playerId().equals(playerId)) {
                // Create new player record with updated URL
                GameSessionPlayer updatedPlayer = new GameSessionPlayer(
                        player.playerId(),
                        player.type(),
                        player.difficulty(),
                        player.side(),
                        playerUrl
                );
                players.set(i, updatedPlayer);
                log.debug("[{}] Updated player URL for player {} in session {}",
                        CLASS_NAME, playerId.id(), gameMatchId.id());
                return;
            }
        }
        log.warn("[{}] Player {} not found in session {}", CLASS_NAME, playerId.id(), gameMatchId.id());
    }

    public void markAsReady() {
        if (state != GameSessionState.STARTED) {
            throw new DomainException(CLASS_NAME + ": Cannot mark GameSession as ready from state " + state);
        }

        this.state = GameSessionState.GAME_READY;
        log.info("[{}] GameSession {} marked as READY", CLASS_NAME, gameMatchId.id());
    }

    public void fail(String errorMessage) {
        if (state == GameSessionState.FINISHED) {
            throw new DomainException(CLASS_NAME + ": Cannot fail a finished GameSession");
        }

        this.state = GameSessionState.FAILED;
        this.errorMessage = errorMessage;
        this.finishedAt = Instant.now();
        log.error("[{}] GameSession {} marked as FAILED: {}", CLASS_NAME, gameMatchId.id(), errorMessage);
    }

    public void finish(String outcome, PlayerId winnerId, Map<String, Object> stats, String status, Map<String, Object> winner, List<Map<String, Object>> achievements) {
        if (state != GameSessionState.STARTED && state != GameSessionState.GAME_READY) {
            throw new DomainException(CLASS_NAME + ": Cannot finish GameSession from state " + state);
        }

        this.state = GameSessionState.FINISHED;
        this.finishedAt = Instant.now();
        this.result = new GameSessionResult(winnerId, stats, outcome, status, winner, achievements);
        log.info("[{}] GameSession {} finished with outcome: {}", CLASS_NAME, gameMatchId.id(), outcome);
    }


    public boolean isCreated() {
        return state == GameSessionState.CREATED;
    }

    public boolean isStarted() {
        return state == GameSessionState.STARTED;
    }

    public boolean isReady() {
        return state == GameSessionState.GAME_READY;
    }

    public boolean isFinished() {
        return state == GameSessionState.FINISHED;
    }

    public boolean isFailed() {
        return state == GameSessionState.FAILED;
    }
}
