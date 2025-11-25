package be.kdg.platform.platformcorebackend.store.adapater.in;

import be.kdg.platform.platformcorebackend.store.adapater.in.response.AddToBasketRequest;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketUseCase;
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

    @PostMapping("/{basketId}/items")
    public void addItem(@PathVariable UUID basketId, @RequestBody AddToBasketRequest request) {
        addToBasketUseCase.handle(new AddToBasketCommand(
                BasketId.from(String.valueOf(basketId)),
                GameId.from(String.valueOf(request.gameId())),
                request.name(),
                request.price()
        ));
    }
}
