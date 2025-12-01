package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface GameJpaRepository extends JpaRepository<GameJpaEntity, UUID> {
}