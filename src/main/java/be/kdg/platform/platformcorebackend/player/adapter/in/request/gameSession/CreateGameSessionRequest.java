package be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;

public record CreateGameSessionRequest(
        String  gameId,
        String  player1Id,
        String  player2Id,
        GameSessionMode mode,
        String callbackUrl
) {}
