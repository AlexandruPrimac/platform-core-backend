package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.GetGameSessionStatsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.LoadGameSessionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Use case implementation for retrieving game session statistics.
 * <p>
 * Returns the complete game session including player stats and outcomes.
 */
@Service
@RequiredArgsConstructor
public class GetGameSessionStatsUseCaseImpl implements GetGameSessionStatsUseCase {

    /**
     * Ports
     */
    private final LoadGameSessionPort loadPort;

    @Override
    public GameSession getStats(UUID matchId) {
        return loadPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalArgumentException("Game session not found: " + matchId));
    }
}
