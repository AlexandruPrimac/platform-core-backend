package be.kdg.platform.platformcorebackend.player.adapter.in.response.player;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for player game view operations.
 */
public record PlayerGameViewResponse(
        UUID gameId,
        String name,
        String description,
        String iconUrl,
        boolean favourite,
        Instant purchasedAt,
        Boolean externalAcl
) {
}