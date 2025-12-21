package be.kdg.platform.platformcorebackend.store.port.in.basket.add;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

/**
 * Command for adding a game to a basket.
 */
public record AddToBasketCommand(
        BasketId basketId,
        GameId gameId
) {
}
