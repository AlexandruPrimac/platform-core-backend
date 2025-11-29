package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.FinishGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.FinishGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.LoadGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FinishGameSessionUseCaseImpl implements FinishGameSessionUseCase {

    private final LoadGameSessionPort loadPort;
    private final UpdateGameSessionPort updatePort;

    @Override
    public void finish(UUID matchId, FinishGameSessionRequest request) {
        GameSession session = loadPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // Convert winnerPlayerId string to PlayerId (can be null for draws)
        PlayerId winnerId = request.winnerPlayerId() != null
            ? PlayerId.from(request.winnerPlayerId())
            : null;

        session.finish(request.outcome(), winnerId, request.stats());

        updatePort.update(session);
    }
}

