package be.kdg.platform.platformcorebackend.store.adapater.in;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.BasketMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.request.BasketResponse;
import be.kdg.platform.platformcorebackend.store.adapater.in.request.RemoveFromBasketRequest;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.AddToBasketRequest;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public BasketResponse getBasket(@PathVariable UUID basketId) {
        Basket basket = getBasketUseCase.handle(basketId);
        return BasketMapper.INSTANCE.toResponse(basket);
    }

    @PostMapping("/{basketId}/items")
    public void addItem(@PathVariable UUID basketId, @RequestBody AddToBasketRequest request) {
        addToBasketUseCase.handle(new AddToBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(String.valueOf(request.gameId()))
        ));
    }

    @DeleteMapping("/{basketId}/items/{gameId}")
    public void removeItem(@PathVariable UUID basketId, @PathVariable String gameId) {
        removeFromBasketUseCase.handle(new RemoveFromBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(gameId)
        ));
    }

    @DeleteMapping("/{basketId}/items")
    public void clearBasket(@PathVariable UUID basketId) {
        clearBasketUseCase.handle(new ClearBasketCommand(
                BasketId.from(basketId.toString())
        ));
    }

    @PostMapping
    public BasketResponse createBasket() {
        Basket basket = createBasketUseCase.handle();
        return BasketMapper.INSTANCE.toResponse(basket);
    }
}
