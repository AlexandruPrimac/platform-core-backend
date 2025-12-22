package be.kdg.platform.platformcorebackend.player.port.in.game.addPurschasedGamesToLibrary;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Command to add purchased games to a player's library.
 * <p>
 * This command is typically created when processing a PlayerGameBoughtEvent,
 * converting the event data into an actionable command for the domain layer.
 *
 * @param playerId the unique identifier of the player who purchased the games
 * @param gameIds the list of game IDs that were purchased
 * @param purchasedAt the timestamp when the purchase occurred
 */
public record AddPurchasedGamesToLibraryCommand(
        UUID playerId,
        List<UUID> gameIds,
        Instant purchasedAt
) {
}
