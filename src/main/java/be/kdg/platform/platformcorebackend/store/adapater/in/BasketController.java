package be.kdg.platform.platformcorebackend.store.adapater.in;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.BasketMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.request.BasketResponse;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.AddToBasketRequest;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class BasketController {

    /**
     * UseCases
     */
    private final AddToBasketUseCase addToBasketUseCase;
    private final CreateBasketUseCase createBasketUseCase;
    private final GetBasketUseCase getBasketUseCase;
    private final RemoveFromBasketUseCase removeFromBasketUseCase;
    private final ClearBasketUseCase clearBasketUseCase;

    @GetMapping("/{basketId}")
    @PreAuthorize("hasAuthority('player')")
    public BasketResponse getBasket(@PathVariable UUID basketId, @AuthenticationPrincipal Jwt jwt) {

        log.info("Request for getting all games by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));

        Basket basket = getBasketUseCase.handle(basketId);
        return BasketMapper.INSTANCE.toResponse(basket);
    }

    @PostMapping("/{basketId}/items")
    @PreAuthorize("hasAuthority('player')")
    public void addItem(@PathVariable UUID basketId, @RequestBody AddToBasketRequest request, @AuthenticationPrincipal Jwt jwt) {

        log.info("Request for adding item to basket by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));

        addToBasketUseCase.handle(new AddToBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(String.valueOf(request.gameId()))
        ));
    }

    @DeleteMapping("/{basketId}/items/{gameId}")
    @PreAuthorize("hasAuthority('player')")
    public void removeItem(@PathVariable UUID basketId, @PathVariable String gameId, @AuthenticationPrincipal Jwt jwt) {

        log.info("Request for removing an item from basket by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));

        removeFromBasketUseCase.handle(new RemoveFromBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(gameId)
        ));
    }

    @DeleteMapping("/{basketId}/items")
    @PreAuthorize("hasAuthority('player')")
    public void clearBasket(@PathVariable UUID basketId, @AuthenticationPrincipal Jwt jwt) {

        log.info("Request for clearing the basket by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));

        clearBasketUseCase.handle(new ClearBasketCommand(
                BasketId.from(basketId.toString())
        ));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('player')")
    public BasketResponse createBasket(@AuthenticationPrincipal Jwt jwt) {

        log.info("Request for creating a basket by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));

        Basket basket = createBasketUseCase.handle();

        log.info("Request for creating a basket by " + jwt.getClaimAsString(StandardClaimNames.EMAIL));
        return BasketMapper.INSTANCE.toResponse(basket);
    }
}
