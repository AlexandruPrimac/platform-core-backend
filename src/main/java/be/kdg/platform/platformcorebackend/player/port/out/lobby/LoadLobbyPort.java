package be.kdg.platform.platformcorebackend.player.port.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.Optional;
import java.util.UUID;

public interface LoadLobbyPort {
    Optional<Lobby> loadById(UUID id);
    Optional<Lobby> loadByInviteCode(String inviteCode);
}
