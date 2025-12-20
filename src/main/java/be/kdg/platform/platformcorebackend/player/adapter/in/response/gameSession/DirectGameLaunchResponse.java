package be.kdg.platform.platformcorebackend.player.adapter.in.response.gameSession;

/**
 * Response DTO for direct game launch (skipping lobby).
 * Contains the game match ID and redirect URL for the player.
 */
public record DirectGameLaunchResponse(
        String matchId,
        String redirectUrl
) {}
