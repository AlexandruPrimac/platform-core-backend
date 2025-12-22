package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.lobby;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.lobby.LobbyMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby.ChooseModeRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby.CreateLobbyRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby.JoinLobbyByInviteCodeRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.lobby.LobbyResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseLobbyModeUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.CreateLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.GetLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller handling all lobby-related actions for authenticated players.
 *
 * <p>
 * Endpoints:
 * <ul>
 *     <li>POST   /api/lobbies                     → Create a new lobby</li>
 *     <li>POST   /api/lobbies/{lobbyId}/mode      → Choose or update the lobby mode</li>
 *     <li>POST   /api/lobbies/{lobbyId}/join      → Join a lobby by ID</li>
 *     <li>POST   /api/lobbies/join-by-code        → Join a lobby using an invite code</li>
 *     <li>GET    /api/lobbies/{lobbyId}           → Retrieve lobby details</li>
 * </ul>
 *
 * <p>
 * All actions require a valid JWT. The playerId is extracted from the token's
 * subject (sub claim), ensuring that clients may only act on behalf of themselves.
 *
 * <p>
 * Domain rules such as ownership validation, join permissions, and mode selection
 * constraints are enforced within the corresponding UseCases.
 */

@Slf4j
@RestController
@RequestMapping("/api/lobbies")
@RequiredArgsConstructor
public class LobbyController {

    private static final String CLASS_NAME = LobbyController.class.getSimpleName();

    /**
     * UseCases
     */
    private final CreateLobbyUseCase createLobbyUseCase;
    private final ChooseLobbyModeUseCase chooseLobbyModeUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final GetLobbyUseCase getLobbyUseCase;

    /**
     * Mappers
     */
    private final LobbyMapper lobbyMapper;

    /**
     * Creates a new lobby for the authenticated player.
     *
     * @param request the payload containing the game ID for which the lobby should be created
     * @param jwt the authenticated player's JWT token
     * @return a {@link ResponseEntity} containing the created lobby response,
     *         or 403 Forbidden if the player ID could not be extracted from the token
     */
    @PostMapping
    public ResponseEntity<LobbyResponse> createLobby(
            @RequestBody CreateLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            log.warn("[{}] Forbidden request: missing or invalid player ID in JWT", CLASS_NAME);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        GameId gid = new GameId(request.gameId());

        log.debug("[{}] Request to create lobby for game {} by authenticated player {}",
                CLASS_NAME, gid.id(), pid.id());

        Lobby lobby = createLobbyUseCase.createLobby(gid, pid);

        log.debug("[{}] Successfully created lobby {} for game {} with owner {}",
                CLASS_NAME, lobby.getId(), gid.id(), pid.id());

        return ResponseEntity.ok(lobbyMapper.toResponse(lobby));
    }

    /**
     * Allows the authenticated lobby owner to set or change the mode of a lobby.
     *
     * @param lobbyId the ID of the lobby as a path parameter
     * @param request the payload containing the desired mode
     * @param jwt the authenticated player's JWT token
     * @return a {@link ResponseEntity} with the updated lobby,
     *         or 403 Forbidden if authentication fails
     */
    @PostMapping("/{lobbyId}/mode")
    public ResponseEntity<LobbyResponse> chooseMode(
            @PathVariable String lobbyId,
            @RequestBody ChooseModeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            log.warn("[{}] Forbidden request: missing or invalid player ID in JWT", CLASS_NAME);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        LobbyId lid = LobbyId.from(lobbyId);

        log.debug("[{}] Request from player {} to choose mode {} for lobby {}",
                CLASS_NAME, pid.id(), request.mode(), lid.id());

        Lobby lobby = chooseLobbyModeUseCase.chooseMode(lid, pid, request.mode().name());

        log.debug("[{}] Player {} successfully set mode {} for lobby {}",
                CLASS_NAME, pid.id(), lobby.getMode(), lid.id());

        return ResponseEntity.ok(lobbyMapper.toResponse(lobby));
    }

    /**
     * Allows the authenticated player to join an existing lobby by lobby ID.
     *
     * @param lobbyId the ID of the lobby the player wants to join
     * @param jwt the authenticated player's JWT token
     * @return a {@link ResponseEntity} containing the updated lobby state,
     *         or 403 Forbidden if the token is invalid
     */
    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyResponse> joinLobby(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);

        if (pid == null) {
            log.warn("[{}] Forbidden request: missing or invalid player ID in JWT", CLASS_NAME);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        LobbyId lid = LobbyId.from(lobbyId);

        log.debug("[{}] Player {} is attempting to join lobby {}",
                CLASS_NAME, pid.id(), lid.id());

        Lobby lobby = joinLobbyUseCase.joinLobby(lid, pid);

        log.debug("[{}] Player {} successfully joined lobby {}",
                CLASS_NAME, pid.id(), lid.id());

        return ResponseEntity.ok(lobbyMapper.toResponse(lobby));
    }

    /**
     * Retrieves the current state of the specified lobby.
     *
     * @param lobbyId the ID of the lobby to fetch
     * @return a {@link ResponseEntity} with the lobby details,
     *         or 404 Not Found if the lobby does not exist
     */
    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyResponse> getLobby(@PathVariable String lobbyId) {
        LobbyId lid = LobbyId.from(lobbyId);

        log.debug("[{}] Request to fetch lobby {}", CLASS_NAME, lid.id());

        return getLobbyUseCase.getLobby(lid)
                .map(lobby -> {
                    log.debug("[{}] Successfully retrieved lobby {}", CLASS_NAME, lid.id());
                    return ResponseEntity.ok(lobbyMapper.toResponse(lobby));
                })
                .orElseGet(() -> {
                    log.warn("[{}] Lobby not found: {}", CLASS_NAME, lid.id());
                    return ResponseEntity.notFound().build();
                });
    }


    /**
     * Allows an authenticated player to join a lobby using a unique invite code.
     *
     * @param request the payload containing the invite code
     * @param jwt the authenticated player's JWT token
     * @return a {@link ResponseEntity} containing the updated lobby,
     *         or 403 Forbidden if the player cannot be authenticated
     */
    @PostMapping("/join-by-code")
    public ResponseEntity<LobbyResponse> joinByInviteCode(
            @RequestBody JoinLobbyByInviteCodeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            log.warn("[{}] Forbidden request: missing or invalid player ID in JWT", CLASS_NAME);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String inviteCode = request.inviteCode();

        log.debug("[{}] Player {} attempting to join lobby via invite code '{}'",
                CLASS_NAME, pid.id(), inviteCode);

        Lobby lobby = joinLobbyUseCase.joinLobbyByInviteCode(inviteCode, pid);

        log.debug("[{}] Player {} successfully joined lobby {} via invite code '{}'",
                CLASS_NAME, pid.id(), lobby.getId().id(), inviteCode);

        return ResponseEntity.ok(lobbyMapper.toResponse(lobby));
    }


    /**
     * Extracts the PlayerId from a JWT (using the 'sub' claim).
     * Returns null if the token does not contain a valid subject.
     *
     * @param jwt the authentication token
     * @return a PlayerId or null if extraction fails
     */
    private PlayerId extractPlayerIdOrForbidden(Jwt jwt) {
        String jwtPlayerId = jwt.getSubject();

        if (jwtPlayerId == null) {
            log.warn("[{}] Missing playerId claim in JWT", CLASS_NAME);
            return null;
        }

        return PlayerId.from(jwtPlayerId);
    }
}
