package be.kdg.platform.platformcorebackend.player.adapter.out.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for player jpa persistence.
 */
public interface PlayerJpaRepository extends JpaRepository<PlayerJpaEntity, UUID> {
    Optional<PlayerJpaEntity> findByNameAndDiscriminator(String displayName, String discriminator);

    List<PlayerJpaEntity> findByNameContainingIgnoreCase(String name);
}