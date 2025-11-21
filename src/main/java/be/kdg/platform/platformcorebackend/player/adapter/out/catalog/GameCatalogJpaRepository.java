package be.kdg.platform.platformcorebackend.player.adapter.out.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GameCatalogJpaRepository extends JpaRepository<GameCatalogJpaEntity, UUID> {

    List<GameCatalogJpaEntity> findByNameContainingIgnoreCase(String namePart);
}
