package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.math.BigDecimal;
import java.util.UUID;

public record WishListGameResponse(
        UUID gameId,
        String name,
        String description,
        String iconUrl,
        BigDecimal price
) {
}
