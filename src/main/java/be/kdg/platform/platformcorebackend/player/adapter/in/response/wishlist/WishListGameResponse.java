package be.kdg.platform.platformcorebackend.player.adapter.in.response.wishlist;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for wish list game operations.
 */
public record WishListGameResponse(
        UUID gameId,
        String name,
        String description,
        String iconUrl,
        BigDecimal price
) {
}
