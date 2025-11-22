package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.UUID;

public interface JoinLobbyUseCase {
    Lobby joinLobby(UUID lobbyId, UUID playerId);
    Lobby joinLobbyByInviteCode(String inviteCode, UUID playerId);
}

