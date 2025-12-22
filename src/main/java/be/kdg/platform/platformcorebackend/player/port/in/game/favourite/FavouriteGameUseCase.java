package be.kdg.platform.platformcorebackend.player.port.in.game.favourite;

/**
 * Use case interface for favourite game use operations.
 */
public interface FavouriteGameUseCase {
    void favouriteGame(FavouriteGameCommand favouriteGameCommand);
}
