package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.controllers;

import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.RegisterGameRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.UpdateGameStatusRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.response.GameResponse;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.*;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register.RegisterGameCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register.RegisterGameUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update.UpdateGameStatusCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update.UpdateGameStatusUseCase;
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
 * REST controller for game registration and management.
 * <p>
 * Provides endpoints for developers to register games and for admins to manage game status.
 */
@Slf4j
@RestController
@RequestMapping("/api/game-registry")
@RequiredArgsConstructor
public class GameRegistryController {

    private static final String CLASS_NAME = GameRegistryController.class.getSimpleName();

    /// UseCases
    private final RegisterGameUseCase registerGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;
    private final UpdateGameStatusUseCase updateGameStatusUseCase;
    private final GetDeveloperGamesUseCase getDeveloperGamesUseCase;

    /**
     * Registers a new game.
     * Returns GameResponse to prevent React "Object not valid" errors.
     */
    @PostMapping("/games")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<GameResponse> registerGame(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody RegisterGameRequest request) {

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
                request.outboundChannel(),
                request.externalAcl(),
                request.hostUrl()
        );

        Game game = registerGameUseCase.registerGame(command);
        return ResponseEntity.ok(GameResponse.from(game));
    }

    /**
     * Lists all registered games (Admin view).
     */
    @GetMapping("/games")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<GameResponse>> getAllGames() {
        log.debug("[{}] Admin requesting list of all games", CLASS_NAME);
        List<Game> games = getAllGamesUseCase.getAllGames();

        return ResponseEntity.ok(games.stream()
                .map(GameResponse::from)
                .toList());
    }

    /**
     * **NEW**: Lists only ACTIVE games (Store view).
     * Fixes the 404 error on the Store page.
     */
    @GetMapping("/active")
    public ResponseEntity<List<GameResponse>> getActiveGames() {
        log.debug("[{}] Fetching active games for public store", CLASS_NAME);

        List<Game> games = getAllGamesUseCase.getAllGames();

        List<GameResponse> activeGames = games.stream()
                .filter(g -> g.getStatus() == GameStatus.ACTIVE)
                .map(GameResponse::from)
                .toList();

        return ResponseEntity.ok(activeGames);
    }

    /**
     * Updates game status (Admin).
     */
    @PutMapping("/games/{gameId}/status")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<GameResponse> updateGameStatus(
            @PathVariable UUID gameId,
            @RequestBody UpdateGameStatusRequest request) {

        log.info("[{}] Admin updating status for game {}", CLASS_NAME, gameId);

        UpdateGameStatusCommand command = new UpdateGameStatusCommand(gameId, request.status());
        Game game = updateGameStatusUseCase.updateStatus(command);

        return ResponseEntity.ok(GameResponse.from(game));
    }

    /**
     * Developer Dashboard view.
     */
    @GetMapping("/my-games")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<List<GameResponse>> getMyGames(@AuthenticationPrincipal Jwt jwt) {
        UUID developerId = UUID.fromString(jwt.getSubject());
        log.debug("[{}] Fetching games for user {}", CLASS_NAME, developerId);

        List<Game> games = getDeveloperGamesUseCase.getGamesByDeveloper(developerId);

        return ResponseEntity.ok(games.stream()
                .map(GameResponse::from)
                .toList());
    }
}