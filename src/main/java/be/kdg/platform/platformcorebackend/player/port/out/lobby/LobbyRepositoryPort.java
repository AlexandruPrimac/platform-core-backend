package be.kdg.platform.platformcorebackend.player.port.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.Optional;
import java.util.UUID;

public interface LobbyRepositoryPort {
    Lobby save(Lobby lobby);
    Optional<Lobby> findById(UUID id);
    Optional<Lobby> findByInviteCode(String inviteCode);
}
