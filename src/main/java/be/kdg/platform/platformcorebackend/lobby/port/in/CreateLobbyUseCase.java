package be.kdg.platform.platformcorebackend.lobby.port.in;

import be.kdg.platform.platformcorebackend.lobby.domain.aggregate.Lobby;

import java.util.UUID;


public interface CreateLobbyUseCase {
    Lobby createLobby(UUID gameId, UUID playerId);
}
