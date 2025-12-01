package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.GetAllGamesUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.RegisterGameCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.RegisterGameUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing the Game Registry.
 * Supports submitting new games (Developer/Admin) and viewing all games (Admin).
 */
@Slf4j
@RestController
@RequestMapping("/api/game-registry")
@RequiredArgsConstructor
public class GameRegistryController {

    public static final String CLASS_NAME = GameRegistryController.class.getName();

    private final RegisterGameUseCase registerGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;

    /**
     * Registers a new game with its messaging channels.
     *
     * @param jwt     the authenticated user (Developer or Admin)
     * @param request the game details
     * @return the registered game
     */
    @PostMapping("/games")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<Game> registerGame(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody RegisterGameRequestDto request) {

        UUID developerId = UUID.fromString(jwt.getSubject());
        log.info("[{}] User {} is registering a new game: {}", CLASS_NAME, developerId, request.name());

        RegisterGameCommand command = new RegisterGameCommand(
                developerId,
                request.name(),
                request.description(),
                request.rules(),
                request.genre(),
                request.iconUrl(),
                request.price(),
                request.inboundChannel(),
                request.outboundChannel()
        );

        Game game = registerGameUseCase.registerGame(command);
        return ResponseEntity.ok(game);
    }

    /**
     * Lists all registered games.
     *
     * @return list of games
     */
    @GetMapping("/games")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<Game>> getAllGames() {
        log.debug("[{}] Admin requesting list of all games", CLASS_NAME);
        return ResponseEntity.ok(getAllGamesUseCase.getAllGames());
    }
}