package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.WishListGameMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerWishlistViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerWishlistView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller handling wishlist actions for authenticated players.
 *
 * <p>
 * Endpoints:
 * <ul>
 *     <li>GET   /api/players/me/wishlist          → View wishlist</li>
 *     <li>POST  /api/players/me/wishlist/{gameId} → Add game to wishlist</li>
 *     <li>DELETE/api/players/me/wishlist/{gameId} → Remove game from wishlist</li>
 * </ul>
 *
 * <p>
 * All actions require a valid JWT. The playerId is extracted from the token's subject (sub claim),
 * ensuring that clients may only modify their own wishlist.
 */
@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerWishlistController {

    /**
     * UseCases
     */
    private final AddGameToWishListUseCase addGameToWishListUseCase;
    private final RemoveGameFromWishListUseCase removeGameFromWishListUseCase;
    private final GetGamesFromWishListUseCase getGamesFromWishListUseCase;

    /**
     * Mappers
     */
    private final WishListGameMapper wishListGameMapper;

    /**
     * GET /api/players/me/wishlist
     *
     * Retrieves the authenticated player's wishlist.
     *
     * @param jwt the JWT authentication token containing the player's ID
     * @return 200 OK with wishlist details, or 403 Forbidden if token is invalid
     */
    @GetMapping("/me/wishlist")
    public ResponseEntity<PlayerWishlistViewResponse> getWishlist(
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        log.debug("[PlayerWishlistController] Request to fetch wishlist for authenticated player {}", pid.id());

        PlayerWishlistView playerWishlistView = getGamesFromWishListUseCase.getGamesFromWishList(pid);
        PlayerWishlistViewResponse response = wishListGameMapper.toResponse(playerWishlistView);

        log.debug("[PlayerWishlistController] Retrieved {} wishlist games for player {}",
                response.games().size(), pid.id());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/players/me/wishlist/{gameId}
     *
     * Adds a game to the authenticated player's wishlist.
     *
     * @param jwt    the JWT authentication token containing the player's ID
     * @param gameId the game to add to the wishlist
     * @return 204 No Content if successful, or 403 Forbidden if token is invalid
     */
    @PostMapping("/me/wishlist/{gameId}")
    public ResponseEntity<Void> add(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        GameId gid = GameId.from(gameId);

        log.debug("[PlayerWishlistController] Request to add game {} to wishlist for authenticated player {}",
                gid.id(), pid.id());

        addGameToWishListUseCase.addGameToWishList(new AddGameToWishListCommand(pid, gid));

        log.debug("[PlayerWishlistController] Successfully added game {} to wishlist for player {}",
                gid.id(), pid.id());

        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/players/me/wishlist/{gameId}
     *
     * Removes a game from the authenticated player's wishlist.
     *
     * @param jwt    the JWT authentication token containing the player's ID
     * @param gameId the game to remove
     * @return 204 No Content if successful, or 403 Forbidden if token is invalid
     */
    @DeleteMapping("/me/wishlist/{gameId}")
    public ResponseEntity<Void> remove(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        GameId gid = GameId.from(gameId);

        log.debug("[PlayerWishlistController] Request to remove game {} from wishlist for authenticated player {}",
                gid.id(), pid.id());

        removeGameFromWishListUseCase.removeGameFromWishList(new RemoveGameFromWishListCommand(pid, gid));

        log.debug("[PlayerWishlistController] Successfully removed game {} from wishlist for player {}",
                gid.id(), pid.id());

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
            log.warn("[PlayerWishlistController] Missing playerId claim in JWT");
            return null;
        }

        return PlayerId.from(jwtPlayerId);
    }
}
