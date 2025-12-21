package be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
/**
 * Command for add game to wish list operations.
 */

public record AddGameToWishListCommand(
        PlayerId playerId,
        GameId gameId
) {
}
