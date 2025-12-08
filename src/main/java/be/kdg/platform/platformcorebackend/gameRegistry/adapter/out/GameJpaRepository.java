package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GameJpaRepository extends JpaRepository<GameJpaEntity, UUID> {
    List<GameJpaEntity> findAllByDeveloperId(UUID developerId);
    //  Finds all games that are currently ACTIVE (for the Store)
    List<GameJpaEntity> findAllByStatus(GameStatus status);
}