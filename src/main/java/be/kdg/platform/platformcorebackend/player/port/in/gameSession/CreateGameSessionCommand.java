package be.kdg.platform.platformcorebackend.player.port.in.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;

import java.util.UUID;

public record CreateGameSessionCommand(
        UUID gameId,
        UUID player1Id,
        UUID player2Id,
        GameSessionMode mode,
        String callbackUrl
) {}

