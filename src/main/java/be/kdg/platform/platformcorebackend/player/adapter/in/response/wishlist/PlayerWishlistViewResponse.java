package be.kdg.platform.platformcorebackend.player.adapter.in.response.wishlist;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for player wishlist view operations.
 */
public record PlayerWishlistViewResponse(
        UUID playerId,
        List<WishListGameResponse> games
) {

}
