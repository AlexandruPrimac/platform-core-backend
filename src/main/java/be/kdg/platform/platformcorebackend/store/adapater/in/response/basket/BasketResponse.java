package be.kdg.platform.platformcorebackend.store.adapater.in.response.basket;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO representing a shopping basket with its items and total price.
 */
public record BasketResponse(
        UUID basketId,
        List<BasketItemResponse> items,
        BigDecimal totalPrice,
        String status
) {
}
