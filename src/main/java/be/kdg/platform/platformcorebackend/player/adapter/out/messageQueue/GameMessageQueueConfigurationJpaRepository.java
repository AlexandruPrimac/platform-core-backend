package be.kdg.platform.platformcorebackend.player.adapter.out.messageQueue;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GameMessageQueueConfigurationJpaRepository
        extends JpaRepository<GameMessageQueueConfigurationJpaEntity, UUID> {

    Optional<GameMessageQueueConfigurationJpaEntity> findByGameId(UUID gameId);
    void deleteByGameId(UUID gameId);
}