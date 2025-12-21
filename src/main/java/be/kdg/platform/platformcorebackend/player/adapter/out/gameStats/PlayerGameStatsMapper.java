package be.kdg.platform.platformcorebackend.player.adapter.out.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapper for player game stats conversions.
 */
@Component
@RequiredArgsConstructor
public class PlayerGameStatsMapper {

    private final ObjectMapper objectMapper;

    public PlayerGameStatsJpaEntity toEntity(PlayerGameStats domain) {
        PlayerGameStatsJpaEntity jpa = new PlayerGameStatsJpaEntity();

        jpa.setPlayerId(domain.getPlayerId().id());
        jpa.setGameId(domain.getGameId().id());
        jpa.setGamesPlayed(domain.getGamesPlayed());
        jpa.setTotalPlaytimeSeconds(domain.getTotalPlaytimeSeconds());
        jpa.setWins(domain.getWins());
        jpa.setLosses(domain.getLosses());
        jpa.setDraws(domain.getDraws());
        jpa.setLastPlayedAt(domain.getLastPlayedAt());

        try {
            jpa.setAggregatedStatsJson(
                    domain.getAggregatedStats().isEmpty() ? null :
                            objectMapper.writeValueAsString(domain.getAggregatedStats())
            );
        } catch (Exception e) {
            throw new RuntimeException("Could not serialize aggregatedStats JSON", e);
        }

        return jpa;
    }

    public PlayerGameStats toDomain(PlayerGameStatsJpaEntity jpa) {
        Map<String, Double> aggregatedStats = new HashMap<>();

        if (jpa.getAggregatedStatsJson() != null) {
            try {
                aggregatedStats = objectMapper.readValue(
                        jpa.getAggregatedStatsJson(),
                        new TypeReference<Map<String, Double>>() {}
                );
            } catch (Exception e) {
                throw new RuntimeException("Could not deserialize aggregatedStats JSON", e);
            }
        }

        return new PlayerGameStats(
                new PlayerId(jpa.getPlayerId()),
                new GameId(jpa.getGameId()),
                jpa.getGamesPlayed(),
                jpa.getTotalPlaytimeSeconds(),
                jpa.getWins(),
                jpa.getLosses(),
                jpa.getDraws(),
                jpa.getLastPlayedAt(),
                aggregatedStats
        );
    }
}
