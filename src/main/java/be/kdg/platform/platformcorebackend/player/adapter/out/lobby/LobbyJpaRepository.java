package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LobbyJpaRepository extends JpaRepository<LobbyJpaEntity, UUID> {
    Optional<LobbyJpaEntity> findByInviteCode(String inviteCode);

}
