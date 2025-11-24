package be.kdg.platform.platformcorebackend.player.adapter.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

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


        if (jpa.getState() == GameSessionState.STARTED) {
            session.start();
        }

        if (jpa.getState() == GameSessionState.FINISHED && result != null) {
            session.finish(String.valueOf(result.winnerPlayerId().id()), result.stats());
        }

        return session;
    }
}
