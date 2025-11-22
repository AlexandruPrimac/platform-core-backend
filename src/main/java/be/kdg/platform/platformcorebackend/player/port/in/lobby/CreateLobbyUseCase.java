package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.UUID;


public interface CreateLobbyUseCase {
    Lobby createLobby(UUID gameId, UUID playerId);
}
