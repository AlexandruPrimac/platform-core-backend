package be.kdg.platform.platformcorebackend.lobby.port.in;

import be.kdg.platform.platformcorebackend.lobby.domain.aggregate.Lobby;

import java.util.UUID;

public interface JoinLobbyUseCase {
    Lobby joinLobby(UUID lobbyId, UUID playerId);
    Lobby joinLobbyByInviteCode(String inviteCode, UUID playerId);
}

