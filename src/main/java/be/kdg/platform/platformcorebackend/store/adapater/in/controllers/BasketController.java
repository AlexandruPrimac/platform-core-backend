package be.kdg.platform.platformcorebackend.store.adapater.in.controllers;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.BasketMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.basket.BasketResponse;
import be.kdg.platform.platformcorebackend.store.adapater.in.request.AddToBasketRequest;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.GetBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.basket.add.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.add.AddToBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.basket.clear.ClearBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.clear.ClearBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.basket.create.CreateBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.basket.remove.RemoveFromBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.remove.RemoveFromBasketUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller exposing basket-related operations such as
 * creating a basket, retrieving its state, and modifying items.
 * <p>
 * All endpoints require an authenticated user with the 'player' authority.
 */
@Slf4j
@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class BasketController {

    private static final String CLASS_NAME = BasketController.class.getSimpleName();

    /// UseCases
    private final AddToBasketUseCase addToBasketUseCase;
    private final CreateBasketUseCase createBasketUseCase;
    private final GetBasketUseCase getBasketUseCase;
    private final RemoveFromBasketUseCase removeFromBasketUseCase;
    private final ClearBasketUseCase clearBasketUseCase;


    /**
     * Retrieves a basket by ID.
     *
     * @param basketId the basket identifier
     * @param jwt      the authenticated user token
     * @return the basket response DTO
     */
    @GetMapping("/{basketId}")
    @PreAuthorize("hasAuthority('player')")
    public BasketResponse getBasket(
            @PathVariable UUID basketId,
            @AuthenticationPrincipal Jwt jwt) {

        log.info("[{}] GET basket {} requested by user {}", CLASS_NAME, basketId,
                jwt.getClaimAsString(StandardClaimNames.EMAIL));

        Basket basket = getBasketUseCase.handle(basketId);

        log.debug("[{}] Basket {} retrieved: {} items, status={}", CLASS_NAME,
                basketId, basket.getItems().size(), basket.getStatus());

        return BasketMapper.INSTANCE.toResponse(basket);
    }


    /**
     * Adds an item to a basket.
     *
     * @param basketId the basket identifier
     * @param request  the request containing the game ID
     * @param jwt      the authenticated user token
     */
    @PostMapping("/{basketId}/items")
    @PreAuthorize("hasAuthority('player')")
    public void addItem(
            @PathVariable UUID basketId,
            @RequestBody AddToBasketRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        log.info("[{}] Add item request: basket={}, game={}, user={}", CLASS_NAME,
                basketId, request.gameId(),
                jwt.getClaimAsString(StandardClaimNames.EMAIL));

        addToBasketUseCase.handle(new AddToBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(String.valueOf(request.gameId()))
        ));

        log.info("[{}] Game {} added to basket {}", CLASS_NAME, request.gameId(), basketId);
    }


    /**
     * Removes a specific item from a basket.
     *
     * @param basketId the basket identifier
     * @param gameId   the game identifier to remove
     * @param jwt      the authenticated user token
     */
    @DeleteMapping("/{basketId}/items/{gameId}")
    @PreAuthorize("hasAuthority('player')")
    public void removeItem(
            @PathVariable UUID basketId,
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {

        log.info("[{}] Remove item request: basket={}, game={}, user={}", CLASS_NAME,
                basketId, gameId,
                jwt.getClaimAsString(StandardClaimNames.EMAIL));

        removeFromBasketUseCase.handle(new RemoveFromBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(gameId)
        ));

        log.info("[{}] Game {} removed from basket {}", CLASS_NAME, gameId, basketId);
    }


    /**
     * Clears all items from the given basket.
     *
     * @param basketId the basket identifier
     * @param jwt      the authenticated user token
     */
    @DeleteMapping("/{basketId}/items")
    @PreAuthorize("hasAuthority('player')")
    public void clearBasket(
            @PathVariable UUID basketId,
            @AuthenticationPrincipal Jwt jwt) {

        log.info("[{}] Clear basket request: basket={}, user={}", CLASS_NAME,
                basketId, jwt.getClaimAsString(StandardClaimNames.EMAIL));

        clearBasketUseCase.handle(new ClearBasketCommand(
                BasketId.from(basketId.toString())
        ));

        log.info("[{}] Basket {} cleared", CLASS_NAME, basketId);
    }


    /**
     * Creates a new basket for the authenticated user.
     *
     * @param jwt user token providing security context
     * @return the created basket response DTO
     */
    @PostMapping
    @PreAuthorize("hasAuthority('player')")
    public BasketResponse createBasket(@AuthenticationPrincipal Jwt jwt) {

        String user = jwt.getClaimAsString(StandardClaimNames.EMAIL);
        log.info("[{}] Create basket request by user {}", CLASS_NAME, user);

        Basket basket = createBasketUseCase.handle();

        log.info("[{}] Basket {} created for user {}", CLASS_NAME, basket.getId(), user);

        return BasketMapper.INSTANCE.toResponse(basket);
    }
}

