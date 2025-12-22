package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository interface for player game library jpa persistence.
 */
public interface PlayerGameLibraryJpaRepository extends JpaRepository<PlayerGameLibraryJpaEntity, UUID> {
}