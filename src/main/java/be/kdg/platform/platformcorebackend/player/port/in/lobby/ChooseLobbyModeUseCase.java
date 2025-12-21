package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.UUID;

/**
 * Use case interface for choose lobby mode use operations.
 */
public interface ChooseLobbyModeUseCase {
    Lobby chooseMode(LobbyId lobbyId, PlayerId playerId, String mode);
}
