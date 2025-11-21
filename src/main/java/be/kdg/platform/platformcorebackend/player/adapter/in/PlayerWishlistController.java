package be.kdg.platform.platformcorebackend.player.adapter.in;


import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.RemoveGameFromWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.RemoveGameFromWishListUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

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

        addGameToWishListUseCase.addGameToWishList(
                new AddGameToWishListCommand(pid, gid)
        );

        log.debug("[PlayerWishlistController] Successfully added game {} to wishlist for player {}",
                gid.id(), pid.id());

        return ResponseEntity.noContent().build();
    }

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

        removeGameFromWishListUseCase.removeGameFromWishList(
                new RemoveGameFromWishListCommand(pid, gid)
        );

        log.debug("[PlayerWishlistController] Successfully removed game {} from wishlist for player {}",
                gid.id(), pid.id());

        return ResponseEntity.noContent().build();
    }

    private PlayerId extractPlayerIdOrForbidden(Jwt jwt) {
        String jwtPlayerId = jwt.getSubject();

        if (jwtPlayerId == null) {
            log.warn("[PlayerWishlistController] Missing playerId claim in JWT");
            return null;
        }

        return PlayerId.from(jwtPlayerId);
    }
}
