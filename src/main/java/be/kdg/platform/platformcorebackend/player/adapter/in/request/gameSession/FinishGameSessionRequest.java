package be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession;

import java.util.Map;

public record FinishGameSessionRequest(
        String outcome,
        String winnerPlayerId,
        Map<String, Object> stats
) {}

