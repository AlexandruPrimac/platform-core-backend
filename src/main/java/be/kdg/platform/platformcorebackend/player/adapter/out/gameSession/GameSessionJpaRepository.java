package be.kdg.platform.platformcorebackend.player.adapter.out.gameSession;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository interface for game session jpa persistence.
 */
public interface GameSessionJpaRepository extends JpaRepository<GameSessionJpaEntity, UUID> {
}
