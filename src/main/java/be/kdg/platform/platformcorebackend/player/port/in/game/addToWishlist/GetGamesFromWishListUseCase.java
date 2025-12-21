package be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case interface for get games from wish list use operations.
 */
public interface GetGamesFromWishListUseCase {
    PlayerWishlistView getGamesFromWishList(PlayerId playerId);
}
