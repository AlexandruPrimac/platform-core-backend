package be.kdg.platform.platformcorebackend.player.port.in.gameSession;


import java.util.UUID;

public record CreateGameSessionCommand(
        UUID lobbyId,
        UUID requesterId
) {}

