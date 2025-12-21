package be.kdg.platform.platformcorebackend.player.adapter.in.response.player;

import java.util.List;

/**
 * Response DTO for player games view operations.
 */
public record PlayerGamesViewResponse(
        List<PlayerGameViewResponse> games
) {
}
