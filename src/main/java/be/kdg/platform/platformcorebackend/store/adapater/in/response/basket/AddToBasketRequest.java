package be.kdg.platform.platformcorebackend.store.adapater.in.response.basket;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for adding a game to a basket.
 */
public record AddToBasketRequest(
        UUID gameId,
        String name,
        BigDecimal price,
        String iconUrl
) {
}
