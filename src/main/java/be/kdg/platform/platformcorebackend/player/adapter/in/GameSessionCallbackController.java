package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.gameSession.GameSessionStatsResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionResult;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.GetGameSessionStatsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-sessions")
@RequiredArgsConstructor
public class GameSessionCallbackController {

    private final GetGameSessionStatsUseCase getGameSessionStatsUseCase;

    @GetMapping("/{matchId}/stats")
    public ResponseEntity<GameSessionStatsResponse> getStats(@PathVariable UUID matchId) {
        GameSession session = getGameSessionStatsUseCase.getStats(matchId);
        return ResponseEntity.ok(toStatsResponse(session));
    }

    private GameSessionStatsResponse toStatsResponse(GameSession session) {
        GameSessionResult result = session.getResult();

        if (result == null) {
            throw new IllegalStateException("Game session has no results yet");
        }

        return new GameSessionStatsResponse(
                session.getGameMatchId().id(),
                session.getGameId().id(),
                result.status(),
                result.outcome(),
                result.stats(),
                result.winner(),
                result.achievements()
        );
    }
}

