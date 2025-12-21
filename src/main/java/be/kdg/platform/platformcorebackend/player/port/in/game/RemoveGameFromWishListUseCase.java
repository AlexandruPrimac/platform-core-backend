package be.kdg.platform.platformcorebackend.player.port.in.game;

/**
 * Use case interface for remove game from wish list use operations.
 */
public interface RemoveGameFromWishListUseCase {
    void removeGameFromWishList(RemoveGameFromWishListCommand command);
}
