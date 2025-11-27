package be.kdg.platform.platformcorebackend.store.port.in.basket.add;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

public record AddToBasketCommand(
        BasketId basketId,
        GameId gameId
) {
}
