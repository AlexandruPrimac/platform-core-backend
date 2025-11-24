package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.GameSessionMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.CreateGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse.CreateGameSessionResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/game-sessions")
public class GameSessionController {

    private final static String CLASS_NAME = GameSessionController.class.getName();

    private final CreateGameSessionUseCase createGameSessionUseCase;

    private final GameSessionMapper mapper;

    @PostMapping
    public ResponseEntity<CreateGameSessionResponse> createGameSession(
            @RequestBody CreateGameSessionRequest request
    ) {
        log.debug("[{}] Request to create game session for gameId={}", CLASS_NAME, request.gameId());

        var command = mapper.toCommand(request);

        GameSession session = createGameSessionUseCase.CreateGameSession(command);
        String launchUrl = "http://localhost:9001/play";

        CreateGameSessionResponse response = mapper.toResponse(session, launchUrl);

        log.debug("[{}] GameSession {} created. Returning launch URL.",
                CLASS_NAME,
                response.matchId());

        return ResponseEntity.ok(response);
    }
}
