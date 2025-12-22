package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.UUID;

/**
 * Use case interface for join lobby use operations.
 */
public interface JoinLobbyUseCase {
    Lobby joinLobby(LobbyId lobbyId, PlayerId playerId);

    Lobby joinLobbyByInviteCode(String inviteCode, PlayerId playerId);
}

