package be.kdg.platform.platformcorebackend.player.adapater.out.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataPlayerRepository extends JpaRepository<PlayerJpaEntity, UUID> {
}