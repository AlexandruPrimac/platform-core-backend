package be.kdg.platform.platformcorebackend.player.port.in.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerWishlistView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case interface for get games from wish list use operations.
 */
public interface GetGamesFromWishListUseCase {
    PlayerWishlistView getGamesFromWishList(PlayerId playerId);
}
