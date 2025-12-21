package be.kdg.platform.platformcorebackend.player.adapter.out.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for game catalog jpa persistence.
 */
public interface GameCatalogJpaRepository extends JpaRepository<GameCatalogJpaEntity, UUID> {
}
