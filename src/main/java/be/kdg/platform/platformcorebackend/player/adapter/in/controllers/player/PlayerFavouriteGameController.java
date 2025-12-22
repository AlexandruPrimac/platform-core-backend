package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.PlayerGamesMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.PlayerGamesViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.favourite.FavouriteGameCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.favourite.FavouriteGameUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.favourite.GetFavouriteGamesUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite.UnfavouriteGameCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite.UnfavouriteGameUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller handling favourite-game actions for authenticated players.
 *
 * <p>
 * Endpoints:
 * <ul>
 *     <li>GET    /api/players/me/favorites          → View favourite games</li>
 *     <li>POST   /api/players/me/favorites/{gameId} → Mark game as favourite</li>
 *     <li>DELETE /api/players/me/favorites/{gameId} → Remove game from favourites</li>
 * </ul>
 *
 * <p>
 * All actions require a valid JWT. The playerId is extracted from the token's subject (sub claim),
 * ensuring that clients may only modify their own favourites.
 *
 * <p>
 * Note: A game can only be favourited if the player owns it. This rule is enforced in the domain layer.
 */
@Slf4j
@RestController
@RequestMapping("/api/players/me/favourites")
@RequiredArgsConstructor
public class PlayerFavouriteGameController {

    private static final String CLASS_NAME = PlayerFavouriteGameController.class.getSimpleName();

    /**
     * UseCases
     */
    private final GetFavouriteGamesUseCase getFavouriteGamesUseCase;
    private final FavouriteGameUseCase favouriteGameUseCase;
    private final UnfavouriteGameUseCase unfavouriteGameUseCase;

    /**
     * Mappers
     */
    private final PlayerGamesMapper playerGamesMapper;

    /**
     * GET /api/players/me/favourites
     *
     * Retrieves all favourite games for the authenticated player.
     *
     * @param jwt the JWT authentication token containing the player's ID
     * @return 200 OK with favourite games, or 403 Forbidden if token is invalid
     */
    @GetMapping()
    public ResponseEntity<PlayerGamesViewResponse> getFavourites(
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        log.debug("[{}] Request to fetch favourite games for authenticated player {}", CLASS_NAME, pid.id());

        PlayerGamesView domainView = getFavouriteGamesUseCase.getFavouriteGames(pid);
        PlayerGamesViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[{}] Retrieved {} favourite games for player {}", CLASS_NAME, response.games().size(), pid.id());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/players/me/favorites/{gameId}
     *
     * Marks a game as favourite for the authenticated player.
     *
     * @param jwt    the JWT authentication token containing the player's ID
     * @param gameId the game to mark as favourite
     * @return 204 No Content if successful, or 403 Forbidden if token is invalid
     */
    @PostMapping("/{gameId}")
    public ResponseEntity<Void> favourite(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        GameId gid = GameId.from(gameId);

        log.debug("[{}] Request to mark game {} as favourite for authenticated player {}", CLASS_NAME, gid.id(), pid.id());

        favouriteGameUseCase.favouriteGame(new FavouriteGameCommand(pid, gid));

        log.debug("[{}] Successfully marked game {} as favourite for player {}", CLASS_NAME, gid.id(), pid.id());

        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/players/me/favourites/{gameId}
     *
     * Removes a game from the authenticated player's favourites.
     *
     * @param jwt    the JWT authentication token containing the player's ID
     * @param gameId the game to remove from favourites
     * @return 204 No Content if successful, or 403 Forbidden if token is invalid
     */
    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> unfavourite(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        GameId gid = GameId.from(gameId);

        log.debug("[{}] Request to unfavourite game {} for authenticated player {}", CLASS_NAME, gid.id(), pid.id());

        unfavouriteGameUseCase.unfavouriteGame(new UnfavouriteGameCommand(pid, gid));

        log.debug("[{}] Successfully unfavoured game {} for player {}", CLASS_NAME, gid.id(), pid.id());

        return ResponseEntity.noContent().build();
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
