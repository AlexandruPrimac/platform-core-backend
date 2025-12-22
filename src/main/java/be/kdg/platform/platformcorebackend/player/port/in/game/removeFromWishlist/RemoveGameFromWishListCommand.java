package be.kdg.platform.platformcorebackend.player.port.in.game.removeFromWishlist;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
/**
 * Command for remove game from wish list operations.
 */

public record RemoveGameFromWishListCommand(
        PlayerId playerId,
        GameId gameId
) {
}
