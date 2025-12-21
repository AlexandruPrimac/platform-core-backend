package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for accessing and managing games in the Game Registry.
 */
public interface GameJpaRepository extends JpaRepository<GameJpaEntity, UUID> {
    List<GameJpaEntity> findAllByDeveloperId(UUID developerId);

    List<GameJpaEntity> findAllByStatus(GameStatus status);
}