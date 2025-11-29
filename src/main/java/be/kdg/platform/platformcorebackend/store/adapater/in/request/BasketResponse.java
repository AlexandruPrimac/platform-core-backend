package be.kdg.platform.platformcorebackend.store.adapater.in.request;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record BasketResponse(
        UUID basketId,
        List<BasketItemResponse> items,
        BigDecimal totalPrice,
        String status
) {
}
