package be.kdg.platform.platformcorebackend.lobby.port.in;


import be.kdg.platform.platformcorebackend.lobby.domain.aggregate.Lobby;

import java.util.Optional;
import java.util.UUID;

public interface GetLobbyUseCase {
    Optional<Lobby> getLobby(UUID lobbyId);
}
