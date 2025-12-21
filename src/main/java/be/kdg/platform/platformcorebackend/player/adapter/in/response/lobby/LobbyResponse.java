package be.kdg.platform.platformcorebackend.player.adapter.in.response.lobby;

import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;

import java.util.UUID;

/**
 * Response DTO for lobby operations.
 */
public record LobbyResponse(
        UUID id,
        String inviteCode,
        UUID gameId,
        UUID ownerPlayerId,
        UUID opponentPlayerId,
        LobbyMode mode,
        LobbyStatus status
) {
}
