package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.gameSession.DirectGameLaunchResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.CreateDirectGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame.CreateDirectGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame.CreateDirectGameSessionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for launching games directly without going through the lobby system.
 * Used for external ACL games (like Chess) that support immediate local/single-player gameplay.
 * <p>
 * Endpoints:
 * <ul>
 *     <li>POST /api/games/{gameId}/play → Launch game directly with AI opponent</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class DirectGameController {

    private static final String CLASS_NAME = DirectGameController.class.getSimpleName();

    /// UseCases
    private final CreateDirectGameSessionUseCase createDirectGameSessionUseCase;

    /**
     * Launches a game directly without going through the lobby system.
     * This endpoint is used for external ACL games that support immediate play.
     * <p>
     * The game must have external_acl = true in the game_catalog table.
     * A game session is created with an AI opponent and the player is redirected to the game.
     *
     * @param gameId the UUID of the game to launch
     * @param jwt    the authenticated player's JWT token
     * @return a {@link ResponseEntity} containing the match ID and redirect URL,
     * or 403 Forbidden if the player ID could not be extracted from the token,
     * or 400 Bad Request if the game does not support direct play
     */
    @PostMapping("/{gameId}/play")
    public ResponseEntity<DirectGameLaunchResponse> playGameDirectly(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId playerId = extractPlayerIdOrForbidden(jwt);
        if (playerId == null) {
            log.warn("[{}] Forbidden request: missing or invalid player ID in JWT", CLASS_NAME);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UUID gameUuid;
        try {
            gameUuid = UUID.fromString(gameId);
        } catch (IllegalArgumentException e) {
            log.warn("[{}] Invalid gameId format: {}", CLASS_NAME, gameId);
            return ResponseEntity.badRequest().build();
        }

        log.info("[{}] Player {} requesting direct play for game {}",
                CLASS_NAME, playerId.id(), gameUuid);

        try {
            CreateDirectGameSessionCommand command = new CreateDirectGameSessionCommand(gameUuid, playerId.id());
            CreateDirectGameSessionResult result = createDirectGameSessionUseCase.createDirectGameSession(command);

            DirectGameLaunchResponse response = new DirectGameLaunchResponse(
                    result.session().getGameMatchId().id().toString(),
                    result.redirectUrl()
            );

            log.info("[{}] Successfully created direct game session {} for player {}",
                    CLASS_NAME, result.session().getGameMatchId().id(), playerId.id());

            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            log.warn("[{}] Failed to create direct game session: {}", CLASS_NAME, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("[{}] Unexpected error creating direct game session: {}",
                    CLASS_NAME, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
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
