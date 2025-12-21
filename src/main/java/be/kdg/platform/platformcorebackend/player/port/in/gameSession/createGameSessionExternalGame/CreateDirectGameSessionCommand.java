package be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame;

import java.util.UUID;

/**
 * Command for creating a game session directly without going through the lobby system.
 * Used for external ACL games (like Chess) that support local/single-player gameplay.
 */
public record CreateDirectGameSessionCommand(
        UUID gameId,
        UUID playerId
) {}
