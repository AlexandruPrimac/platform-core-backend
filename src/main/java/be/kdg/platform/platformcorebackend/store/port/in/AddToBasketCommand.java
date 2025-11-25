package be.kdg.platform.platformcorebackend.store.port.in;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;

public record AddToBasketCommand(
        BasketId basketId,
        GameId gameId,
        String name,
        BigDecimal price
) {
}
