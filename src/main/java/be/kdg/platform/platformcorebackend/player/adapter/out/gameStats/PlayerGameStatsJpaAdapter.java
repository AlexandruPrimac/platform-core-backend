package be.kdg.platform.platformcorebackend.player.adapter.out.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.UpdatePlayerGameStatsPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * Adapter for player game stats jpa persistence.
 */

@Component
@RequiredArgsConstructor
public class PlayerGameStatsJpaAdapter implements LoadPlayerGameStatsPort, UpdatePlayerGameStatsPort {

    private static final String CLASS_NAME = PlayerGameStatsJpaAdapter.class.getSimpleName();

    private final PlayerGameStatsRepository repository;
    private final PlayerGameStatsMapper mapper;

    @Override
    public Optional<PlayerGameStats> loadByPlayerIdAndGameId(PlayerId playerId, GameId gameId) {
        return repository.findByPlayerIdAndGameId(playerId.id(), gameId.id())
                .map(mapper::toDomain);
    }

    @Override
    public List<PlayerGameStats> loadAllByPlayerId(PlayerId playerId) {
        return repository.findAllByPlayerId(playerId.id())
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerGameStats> loadAllByPlayerIdOrderByMostPlayed(PlayerId playerId) {
        return repository.findAllByPlayerIdOrderByGamesPlayedDesc(playerId.id())
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlayerGameStats> loadAllByPlayerIdOrderByMostPlaytime(PlayerId playerId) {
        return repository.findAllByPlayerIdOrderByTotalPlaytimeSecondsDesc(playerId.id())
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void update(PlayerGameStats stats) {
        PlayerGameStatsJpaEntity jpa = repository
                .findByPlayerIdAndGameId(stats.getPlayerId().id(), stats.getGameId().id())
                .orElse(new PlayerGameStatsJpaEntity());

        PlayerGameStatsJpaEntity updated = mapper.toEntity(stats);
        updated.setId(jpa.getId()); // Preserve ID if it exists

        repository.save(updated);
    }
}
