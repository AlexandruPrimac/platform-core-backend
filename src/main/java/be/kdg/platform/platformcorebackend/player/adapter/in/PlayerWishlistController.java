package be.kdg.platform.platformcorebackend.player.adapter.in;


import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerWishlistController {

    /**
     * UseCases
     */
    private final AddGameToWishListUseCase addGameToWishListUseCase;


    @PostMapping("/me/wishlist/{gameId}")
    public ResponseEntity<Void> add(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String gameId
    ) {
        String jwtPlayerId = jwt.getSubject();

        if (jwtPlayerId == null) {
            log.warn("[PlayerWishlistController] Missing playerId claim in JWT");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        PlayerId pid = PlayerId.from(jwtPlayerId);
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

}
