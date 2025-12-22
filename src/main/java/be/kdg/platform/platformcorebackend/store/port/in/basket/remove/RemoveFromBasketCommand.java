package be.kdg.platform.platformcorebackend.store.port.in.basket.remove;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
/**
 * Command for remove from basket operations.
 */

public record RemoveFromBasketCommand(
        BasketId basketId,
        GameId gameId
) {
}
