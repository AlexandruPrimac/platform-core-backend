package be.kdg.platform.platformcorebackend.store.adapater.in.response.basket;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO representing a single item in a basket.
 */
public record BasketItemResponse(
        UUID gameId,
        String name,
        BigDecimal price,
        String iconUrl
) {
}
