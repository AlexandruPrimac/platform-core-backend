package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.CreatePlayerCommandMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.PlayerMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.player.CreatePlayerRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.PlayerResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.port.in.player.create.CreatePlayerCommand;
import be.kdg.platform.platformcorebackend.player.port.in.player.create.CreatePlayerUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.player.GetPlayersUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.player.GetPlayerUseCase;
import lombok.RequiredArgsConstructor;
import be.kdg.platform.platformcorebackend.player.port.in.player.SearchPlayersUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller responsible for exposing read operations
 * for the Player bounded context.
 *
 * <p>This controller delegates business logic to the input ports:
 * {@link GetPlayersUseCase} and {@link GetPlayerUseCase},
 * ensuring a clean hexagonal architecture structure.</p>
 *
 * <p>Each returned domain object is converted into a
 * {@link PlayerResponse} DTO through the {@link PlayerMapper}
 * to decouple internal domain logic from HTTP exposure.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private static final String CLASS_NAME = PlayerController.class.getSimpleName();

    /**
     * UseCases
     */
    private final GetPlayersUseCase getPlayersUseCase;
    private final GetPlayerUseCase getPlayerUseCase;
    private final CreatePlayerUseCase createPlayerUseCase;
    private final SearchPlayersUseCase searchPlayersUseCase;

    /**
     * Mappers
     */
    private final PlayerMapper playerMapper;
    private final CreatePlayerCommandMapper createPlayerCommandMapper;

    /**
     * Retrieves all registered players.
     *
     * <p>This endpoint provides a complete overview of all players stored
     * in the system. Domain objects are mapped to {@link PlayerResponse}
     * DTOs before being returned.</p>
     *
     * @return a list of {@link PlayerResponse} objects
     */
    @GetMapping
    public List<PlayerResponse> getAllPlayers() {
        log.debug("[{}] GET /api/players", CLASS_NAME);

        return getPlayersUseCase.getAllPlayers().stream()
                .map(playerMapper::toPlayerResponse)
                .toList();
    }

    /**
     * Retrieves a specific player by their unique UUID.
     *
     * <p>If the player does not exist, a {@code PlayerNotFoundException}
     * will be thrown by the corresponding use case and handled by a global
     * exception handler (if configured).</p>
     *
     * @param playerId the UUID of the player to retrieve
     * @return the corresponding {@link PlayerResponse} object
     */
    @GetMapping("/{playerId}")
    public PlayerResponse getPlayerById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID playerId) {
        log.debug("[{}] GET /api/players/{}", CLASS_NAME, playerId);

        return playerMapper.toPlayerResponse(
                getPlayerUseCase.getPlayerById(playerId)
        );
    }

    /**
     * Handles HTTP POST request to create a new Player.
     *
     * <p>This endpoint receives a {@link CreatePlayerRequest}, maps it to a
     * {@link CreatePlayerCommand}, and delegates the business logic to the
     * {@link CreatePlayerUseCase}. The created Player aggregate is then mapped
     * back into a {@link PlayerResponse} for API output.</p>
     *
     * @param request the incoming HTTP request body containing the player's
     *                data (ID, name, email, avatar URL, bio)
     * @return a {@link PlayerResponse} representing the newly created player
     */
    @PostMapping
    public PlayerResponse createPlayer(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreatePlayerRequest request
    ) {
        log.debug("[{}] POST /api/players {}", CLASS_NAME, jwt.getSubject());

        String keycloakUserId = jwt.getSubject();

        CreatePlayerCommand command = createPlayerCommandMapper.toCommand(keycloakUserId, request);

        Player createdPlayer = createPlayerUseCase.createPlayer(command);

        return playerMapper.toPlayerResponse(createdPlayer);
    }

    @GetMapping("/search")
    public List<PlayerResponse> searchPlayers(@RequestParam String query) {
        log.debug("[{}] GET /api/players/search?query={}", CLASS_NAME, query);
        return searchPlayersUseCase.searchPlayers(query).stream()
                .map(playerMapper::toPlayerResponse)
                .toList();
    }
}