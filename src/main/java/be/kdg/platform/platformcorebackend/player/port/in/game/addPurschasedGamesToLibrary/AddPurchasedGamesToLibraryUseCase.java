package be.kdg.platform.platformcorebackend.player.port.in.game.addPurschasedGamesToLibrary;

/**
 * Use case for adding purchased games to a player's library.
 * <p>
 * This use case is triggered when a player completes a purchase,
 * adding the bought games to their library as owned items.
 */
public interface AddPurchasedGamesToLibraryUseCase {

    /**
     * Adds purchased games to the player's library.
     * <p>
     * If the player doesn't have a library yet, one will be created.
     * All games in the command are added as owned items with the purchase timestamp.
     *
     * @param command the command containing player ID, list of game IDs, and purchase timestamp
     */
    void handle(AddPurchasedGamesToLibraryCommand command);
}
