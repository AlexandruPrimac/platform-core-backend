package be.kdg.platform.platformcorebackend.store.port.in.basket.remove;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

public record RemoveFromBasketCommand(
        BasketId basketId,
        GameId gameId
) {
}
