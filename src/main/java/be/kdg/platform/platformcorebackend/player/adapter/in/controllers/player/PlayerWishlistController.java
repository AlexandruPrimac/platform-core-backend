package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.game.WishListGameMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.wishlist.PlayerWishlistViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.AddGameToWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.AddGameToWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.GetGamesFromWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.removeFromWishlist.RemoveGameFromWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.removeFromWishlist.RemoveGameFromWishListUseCase;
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
@RequestMapping("/api/players/me/wishlist")
@RequiredArgsConstructor
public class PlayerWishlistController {

    private static final String CLASS_NAME = PlayerWishlistController.class.getSimpleName();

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
    @GetMapping()
    public ResponseEntity<PlayerWishlistViewResponse> getWishlist(
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        log.debug("[{}] Request to fetch wishlist for authenticated player {}", CLASS_NAME, pid.id());

        PlayerWishlistView playerWishlistView = getGamesFromWishListUseCase.getGamesFromWishList(pid);
        PlayerWishlistViewResponse response = wishListGameMapper.toResponse(playerWishlistView);

        log.debug("[{}] Retrieved {} wishlist games for player {}",
                CLASS_NAME, response.games().size(), pid.id());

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
    @PostMapping("/{gameId}")
    public ResponseEntity<Void> add(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        GameId gid = GameId.from(gameId);

        log.debug("[{}] Request to add game {} to wishlist for authenticated player {}",
                CLASS_NAME, gid.id(), pid.id());

        addGameToWishListUseCase.addGameToWishList(new AddGameToWishListCommand(pid, gid));

        log.debug("[{}] Successfully added game {} to wishlist for player {}",
                CLASS_NAME, gid.id(), pid.id());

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
    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> remove(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        PlayerId pid = extractPlayerIdOrForbidden(jwt);
        if (pid == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        GameId gid = GameId.from(gameId);

        log.debug("[{}] Request to remove game {} from wishlist for authenticated player {}",
                CLASS_NAME, gid.id(), pid.id());

        removeGameFromWishListUseCase.removeGameFromWishList(new RemoveGameFromWishListCommand(pid, gid));

        log.debug("[{}] Successfully removed game {} from wishlist for player {}",
                CLASS_NAME, gid.id(), pid.id());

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
