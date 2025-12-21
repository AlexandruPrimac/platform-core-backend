package be.kdg.platform.platformcorebackend.player.adapter.in.response.player;

import java.util.UUID;

/**
 * Response DTO for player operations.
 */
public record PlayerResponse(
        UUID id,
        PlayerInfoResponse playerInfoResponse
) {
}