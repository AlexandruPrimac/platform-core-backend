package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import java.util.UUID;

/**
 * Request DTO for create lobby operations.
 */
public record CreateLobbyRequest(
        UUID gameId
) {
}
