package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.achievement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for game achievement jpa persistence.
 */
public interface GameAchievementJpaRepository extends JpaRepository<GameAchievementJpaEntity, UUID> {

    Optional<GameAchievementJpaEntity> findByAchievementKey(String achievementKey);

    Optional<GameAchievementJpaEntity> findByGameIdAndAchievementKey(
            UUID gameId,
            String achievementKey
    );
}
