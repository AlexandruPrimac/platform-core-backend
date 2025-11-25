package be.kdg.platform.platformcorebackend.player.adapter.out.gameSession;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GameSessionJpaRepository extends JpaRepository<GameSessionJpaEntity, UUID> {
}
