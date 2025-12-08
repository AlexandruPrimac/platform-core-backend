package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@RestController
@RequestMapping("/api/game-registry")
public class GameRegistryController {

    public static final String CLASS_NAME = GameRegistryController.class.getName();


    private static final Logger log = LoggerFactory.getLogger(GameRegistryController.class);

    private final RegisterGameUseCase registerGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;
    private final UpdateGameStatusUseCase updateGameStatusUseCase;
    private final GetDeveloperGamesUseCase getDeveloperGamesUseCase;
    private final GetActiveGamesUseCase getActiveGamesUseCase;
    private final GetGameByIdUseCase getGameByIdUseCase;


    public GameRegistryController(RegisterGameUseCase registerGameUseCase,
                                  GetAllGamesUseCase getAllGamesUseCase,
                                  UpdateGameStatusUseCase updateGameStatusUseCase,
                                  GetDeveloperGamesUseCase getDeveloperGamesUseCase,
                                  GetActiveGamesUseCase getActiveGamesUseCase,
                                  GetGameByIdUseCase getGameByIdUseCase) {
        this.registerGameUseCase = registerGameUseCase;
        this.getAllGamesUseCase = getAllGamesUseCase;
        this.updateGameStatusUseCase = updateGameStatusUseCase;
        this.getDeveloperGamesUseCase = getDeveloperGamesUseCase;
        this.getActiveGamesUseCase = getActiveGamesUseCase;
        this.getGameByIdUseCase = getGameByIdUseCase;
    }

    /**
     * Registers a new game with its messaging channels.
     *
     * @param jwt     the authenticated user (Developer or Admin)
     * @param request the game details
     * @return the registered game response
     */
    @PostMapping("/games")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<GameResponse> registerGame(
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
        // Map domain object to DTO to avoid nested Value Objects in JSON
        return ResponseEntity.ok(toResponse(game));
    }

    /**
     * Lists all registered games.
     *
     * @return list of games
     */
    @GetMapping("/games")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<GameResponse>> getAllGames() {
        log.debug("[{}] Admin requesting list of all games", CLASS_NAME);

        List<GameResponse> response = getAllGamesUseCase.getAllGames().stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * Public endpoint for the Store Catalog.
     * Returns ONLY games that are ACTIVE (Approved).
     */
    @GetMapping("/active")
    @PreAuthorize("permitAll()") // Players don't need to be admins to see the store
    public ResponseEntity<List<GameResponse>> getActiveGames() {
        log.debug("[{}] Fetching ACTIVE games for Store Catalog", CLASS_NAME);

        List<GameResponse> response = getActiveGamesUseCase.getActiveGames().stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves details for a specific game by its ID.
     * Public access so the Store Page can show game details.
     */
    @GetMapping("/games/{gameId}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<GameResponse> getGameById(@PathVariable UUID gameId) {
        log.debug("[{}] Fetching details for game {}", CLASS_NAME, gameId);

        Game game = getGameByIdUseCase.getGameById(new GameId(gameId));

        return ResponseEntity.ok(toResponse(game));
    }

    /**
     * Updates the status of a specific game.
     * <p>
     * This endpoint is restricted to administrators. It allows disabling games that are
     * broken or under maintenance.
     * </p>
     *
     * @param gameId the UUID of the game to update
     * @param request the request body containing the new status
     * @return the updated game object
     */
    @PutMapping("/games/{gameId}/status")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<GameResponse> updateGameStatus(
            @PathVariable UUID gameId,
            @RequestBody UpdateGameStatusRequestDto request) {

        log.info("[{}] Admin updating status for game {}", CLASS_NAME, gameId);

        UpdateGameStatusCommand command = new UpdateGameStatusCommand(gameId, request.status());
        Game game = updateGameStatusUseCase.updateStatus(command);

        return ResponseEntity.ok(toResponse(game));
    }

    /**
     * Retrieves the list of games registered by the currently authenticated developer.
     *
     * @param jwt the security token containing the developer's ID (sub)
     * @return a list of game objects owned by the developer
     */
    @GetMapping("/my-games")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<List<GameResponse>> getMyGames(@AuthenticationPrincipal Jwt jwt) {
        UUID developerId = UUID.fromString(jwt.getSubject());
        log.debug("[{}] Fetching games for user {}", CLASS_NAME, developerId);

        List<GameResponse> response = getDeveloperGamesUseCase.getGamesByDeveloper(developerId).stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    // --- Helper Method to Flatten Domain Objects ---

    private GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId().id(),
                game.getDeveloperId().id(),
                game.getName(),
                game.getDescription(),
                game.getRules(),
                game.getGenre(),
                game.getIconUrl(),
                game.getPrice(),
                game.getStatus(),
                game.getInboundChannel(),
                game.getOutboundChannel()
        );
    }
}