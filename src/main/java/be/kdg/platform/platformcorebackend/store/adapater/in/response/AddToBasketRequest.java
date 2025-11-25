package be.kdg.platform.platformcorebackend.store.adapater.in.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AddToBasketRequest(
        UUID gameId,
        String name,
        BigDecimal price
) {
}
