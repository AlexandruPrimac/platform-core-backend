package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.FinishGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.FinishGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.LoadGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Use case implementation for finishing a game session.
 * <p>
 * Records the game outcome, updates session status, and publishes
 * an event for stats tracking and achievement processing.
 */
@Service
@RequiredArgsConstructor
public class FinishGameSessionUseCaseImpl implements FinishGameSessionUseCase {

    /**
     * Ports
     */
    private final LoadGameSessionPort loadPort;
    private final UpdateGameSessionPort updatePort;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void finish(UUID matchId, FinishGameSessionRequest request) {
        GameSession session = loadPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // Convert winnerPlayerId string to PlayerId (can be null for draws)
        PlayerId winnerId = request.winnerPlayerId() != null
            ? PlayerId.from(request.winnerPlayerId())
            : null;

        session.finish(request.outcome(), winnerId, request.stats(), request.status(), request.winner(), request.achievements());

        updatePort.update(session);

        // Publish event for stats tracking
        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                session.getGameMatchId(),
                session.getGameId(),
                session.getPlayers(),
                winnerId,
                request.outcome(),
                session.getStartedAt(),
                session.getFinishedAt(),
                request.stats()
        );
        eventPublisher.publishEvent(event);
    }
}

