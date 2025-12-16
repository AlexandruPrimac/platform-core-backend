package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.achievement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameAchievementJpaRepository extends JpaRepository<GameAchievementJpaEntity, UUID> {

    List<GameAchievementJpaEntity> findAllByGameId(UUID gameId);

    Optional<GameAchievementJpaEntity> findByAchievementKey(String achievementKey);

    Optional<GameAchievementJpaEntity> findByGameIdAndAchievementKey(
            UUID gameId,
            String achievementKey
    );
}
