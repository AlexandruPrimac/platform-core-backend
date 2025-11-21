package be.kdg.platform.platformcorebackend.lobby.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LobbyJpaRepository extends JpaRepository<LobbyJpaEntity, UUID> {
    Optional<LobbyJpaEntity> findByInviteCode(String inviteCode);

}
