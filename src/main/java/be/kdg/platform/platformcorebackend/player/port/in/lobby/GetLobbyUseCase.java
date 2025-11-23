package be.kdg.platform.platformcorebackend.player.port.in.lobby;


import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;

import java.util.Optional;
import java.util.UUID;

public interface GetLobbyUseCase {
    Optional<Lobby> getLobby(LobbyId lobbyId);
}
