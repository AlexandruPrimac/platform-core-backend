package be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite;

/**
 * Use case interface for unfavourite game use operations.
 */
public interface UnfavouriteGameUseCase {
    void unfavouriteGame(UnfavouriteGameCommand command);
}
