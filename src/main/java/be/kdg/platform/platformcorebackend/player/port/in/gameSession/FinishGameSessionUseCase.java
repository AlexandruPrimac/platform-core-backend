package be.kdg.platform.platformcorebackend.player.port.in.gameSession;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.FinishGameSessionRequest;

import java.util.UUID;

public interface FinishGameSessionUseCase {
    void finish(UUID matchId, FinishGameSessionRequest request);
}
