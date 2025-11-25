package be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse;

import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;

import java.util.List;
import java.util.UUID;

public record CreateGameSessionResponse(
        UUID sessionId,
        UUID gameId,
        GameSessionMode mode,
        List<PlayerInfoResponse> players,
        String launchUrl,
        String callbackUrl
) {
}
