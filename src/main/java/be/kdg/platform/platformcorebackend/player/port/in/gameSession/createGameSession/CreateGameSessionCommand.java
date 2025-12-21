package be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSession;


import java.util.UUID;
/**
 * Command for create game session operations.
 */

public record CreateGameSessionCommand(
        UUID lobbyId,
        UUID requesterId
) {}

