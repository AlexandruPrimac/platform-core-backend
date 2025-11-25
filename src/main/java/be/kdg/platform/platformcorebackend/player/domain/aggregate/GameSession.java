package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Getter
public class GameSession {

    public static final String CLASS_NAME = GameSession.class.getName();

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

    public void finish(String winnerPlayerId, Map<String, Object> stats) {
        if (state != GameSessionState.STARTED) {
            throw new DomainException(CLASS_NAME + ": Cannot finish GameSession from state " + state);
        }

        this.state = GameSessionState.FINISHED;
        this.finishedAt = Instant.now();
        PlayerId winnerId = PlayerId.from(winnerPlayerId);
        this.result = new GameSessionResult(winnerId, stats);
    }


    public boolean isCreated() { return state == GameSessionState.CREATED; }
    public boolean isStarted() { return state == GameSessionState.STARTED; }
    public boolean isFinished() { return state == GameSessionState.FINISHED; }
}
