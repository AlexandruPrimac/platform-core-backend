package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.FinishGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.FinishGameSessionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-sessions")
@RequiredArgsConstructor
public class GameSessionCallbackController {

    private final FinishGameSessionUseCase finishGameSessionUseCase;

    @PostMapping("/{matchId}/finish")
    public ResponseEntity<Void> finishGame(
            @PathVariable UUID matchId,
            @RequestBody FinishGameSessionRequest request
    ) {
        finishGameSessionUseCase.finish(matchId, request);
        return ResponseEntity.ok().build();
    }
}

