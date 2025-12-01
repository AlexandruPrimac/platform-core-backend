package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GameJpaRepository extends JpaRepository<GameJpaEntity, UUID> {
    List<GameJpaEntity> findAllByDeveloperId(UUID developerId);
}