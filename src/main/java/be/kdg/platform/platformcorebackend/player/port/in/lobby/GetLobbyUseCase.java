package be.kdg.platform.platformcorebackend.player.port.in.lobby;


import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;

import java.util.Optional;
import java.util.UUID;

/**
 * Use case interface for get lobby use operations.
 */
public interface GetLobbyUseCase {
    Optional<Lobby> getLobby(LobbyId lobbyId);
}
