package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

import java.util.UUID;

public interface ChooseLobbyModeUseCase {
    Lobby chooseMode(UUID lobbyId, UUID playerId, String mode);
}
