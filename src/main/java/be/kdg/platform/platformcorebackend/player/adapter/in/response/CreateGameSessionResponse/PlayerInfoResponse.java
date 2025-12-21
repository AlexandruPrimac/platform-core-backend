package be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse;

import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;

import java.util.UUID;

/**
 * Response DTO for player info operations.
 */
public record PlayerInfoResponse(
        UUID playerId,
        GameSessionPlayerType type,
        GameSessionSide side,
        String playerUrl
) {
}