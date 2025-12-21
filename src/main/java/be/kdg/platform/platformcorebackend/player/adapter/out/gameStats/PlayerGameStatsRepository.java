package be.kdg.platform.platformcorebackend.player.adapter.out.gameStats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for player game stats' persistence.
 */
@Repository
public interface PlayerGameStatsRepository extends JpaRepository<PlayerGameStatsJpaEntity, UUID> {

    Optional<PlayerGameStatsJpaEntity> findByPlayerIdAndGameId(UUID playerId, UUID gameId);

    List<PlayerGameStatsJpaEntity> findAllByPlayerId(UUID playerId);

    List<PlayerGameStatsJpaEntity> findAllByPlayerIdOrderByGamesPlayedDesc(UUID playerId);

    List<PlayerGameStatsJpaEntity> findAllByPlayerIdOrderByTotalPlaytimeSecondsDesc(UUID playerId);
}
