package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.AchievementCatalogId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for achievement catalog jpa persistence.
 */
public interface AchievementCatalogJpaRepository extends JpaRepository<AchievementCatalogJpaEntity, AchievementCatalogId> {

    @Query("SELECT a FROM AchievementCatalogJpaEntity a WHERE a.id.gameId = :gameId")
    List<AchievementCatalogJpaEntity> findAllByGameId(@Param("gameId") UUID gameId);
}
