package be.kdg.platform.platformcorebackend.store.adapater.in;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.BasketMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.request.BasketResponse;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.AddToBasketRequest;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.CreateBasketUseCase;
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

    @PostMapping("/{basketId}/items")
    public void addItem(@PathVariable UUID basketId, @RequestBody AddToBasketRequest request) {
        addToBasketUseCase.handle(new AddToBasketCommand(
                BasketId.from(basketId.toString()),
                GameId.from(String.valueOf(request.gameId())) // only pass gameId now
        ));
    }

    @PostMapping
    public BasketResponse createBasket() {
        Basket basket = createBasketUseCase.handle();
        return BasketMapper.INSTANCE.toResponse(basket);
    }
}
