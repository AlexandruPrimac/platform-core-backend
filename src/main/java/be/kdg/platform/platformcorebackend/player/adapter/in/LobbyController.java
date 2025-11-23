package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.LobbyMapper;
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
