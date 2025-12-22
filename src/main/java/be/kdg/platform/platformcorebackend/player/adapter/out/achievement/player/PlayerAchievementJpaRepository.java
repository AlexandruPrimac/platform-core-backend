package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerAchievementId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for player achievement jpa persistence.
 */
public interface PlayerAchievementJpaRepository extends JpaRepository<PlayerAchievementJpaEntity, PlayerAchievementId> {

    @Query("SELECT p FROM PlayerAchievementJpaEntity p WHERE p.id.playerId = :playerId AND p.id.gameId = :gameId")
    List<PlayerAchievementJpaEntity> findAllByPlayerIdAndGameId(
            @Param("playerId") UUID playerId,
            @Param("gameId") UUID gameId
    );
}
