package be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

/**
 * Result of creating a direct game session (without lobby).
 * Contains the game session and the redirect URL for the player.
 */
public record CreateDirectGameSessionResult(
        GameSession session,
        String redirectUrl
) {}
