package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.util.List;
import java.util.UUID;

public record PlayerWishlistViewResponse(
        UUID playerId,
        List<WishListGameResponse> games
) {

}
