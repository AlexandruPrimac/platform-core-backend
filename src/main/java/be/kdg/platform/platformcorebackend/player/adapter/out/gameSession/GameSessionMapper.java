package be.kdg.platform.platformcorebackend.player.adapter.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper for game session conversions.
 */
@Component
@RequiredArgsConstructor
public class GameSessionMapper {

    private final ObjectMapper objectMapper;

    public GameSessionJpaEntity toEntity(GameSession domain) {
        GameSessionJpaEntity jpa = new GameSessionJpaEntity();

        jpa.setMatchId(domain.getGameMatchId().id());
        jpa.setGameId(domain.getGameId().id());
        jpa.setMode(domain.getGameSessionMode());
        jpa.setState(domain.getState());

        jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setStartedAt(domain.getStartedAt());
        jpa.setFinishedAt(domain.getFinishedAt());

        jpa.setCallbackUrl(domain.getCallbackUrl());
        jpa.setErrorMessage(domain.getErrorMessage());

        try {
            jpa.setPlayersJson(objectMapper.writeValueAsString(domain.getPlayers()));
        } catch (Exception e) {
            throw new RuntimeException("Could not serialize GameSession.players JSON", e);
        }

        try {
            jpa.setResultJson(domain.getResult() == null ? null :
                    objectMapper.writeValueAsString(domain.getResult()));
        } catch (Exception e) {
            throw new RuntimeException("Could not serialize GameSession.result JSON", e);
        }

        return jpa;
    }

    public GameSession toDomain(GameSessionJpaEntity jpa) {

        List<GameSessionPlayer> players;
        GameSessionResult result = null;

        try {
            players = objectMapper.readValue(
                    jpa.getPlayersJson(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, GameSessionPlayer.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Could not deserialize GameSession.players JSON", e);
        }

        if (jpa.getResultJson() != null) {
            try {
                result = objectMapper.readValue(
                        jpa.getResultJson(),
                        GameSessionResult.class
                );
            } catch (Exception e) {
                throw new RuntimeException("Could not deserialize GameSession.result JSON", e);
            }
        }


        GameSession session = GameSession.create(
                new GameMatchId(jpa.getMatchId()),
                new GameId(jpa.getGameId()),
                players,
                jpa.getMode(),
                jpa.getCallbackUrl()
        );

        // Restore session state
        if (jpa.getState() == GameSessionState.STARTED) {
            session.start();
        } else if (jpa.getState() == GameSessionState.GAME_READY) {
            session.start();
            session.markAsReady();
        } else if (jpa.getState() == GameSessionState.FINISHED && result != null) {
            session.start();
            // Note: outcome is now stored directly in result
            String outcome = result.outcome() != null ? result.outcome() : "COMPLETED";
            session.finish(outcome, result.winnerPlayerId(), result.stats(), result.status(), result.winner(), result.achievements());
        } else if (jpa.getState() == GameSessionState.FAILED) {
            session.start();
            session.fail(jpa.getErrorMessage() != null ? jpa.getErrorMessage() : "Unknown error");
        }

        return session;
    }
}
