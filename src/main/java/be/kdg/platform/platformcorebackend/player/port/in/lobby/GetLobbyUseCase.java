package be.kdg.platform.platformcorebackend.player.port.in.lobby;


import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.Optional;
import java.util.UUID;

public interface GetLobbyUseCase {
    Optional<Lobby> getLobby(UUID lobbyId);
}
