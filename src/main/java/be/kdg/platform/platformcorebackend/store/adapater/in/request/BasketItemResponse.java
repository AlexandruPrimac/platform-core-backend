package be.kdg.platform.platformcorebackend.store.adapater.in.request;

import java.math.BigDecimal;
import java.util.UUID;

public record BasketItemResponse(
        UUID gameId,
        String name,
        BigDecimal price,
        String iconUrl
) {
}
