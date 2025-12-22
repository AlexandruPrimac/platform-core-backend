package be.kdg.platform.platformcorebackend.player.port.in.game.favourite;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
/**
 * Command for favourite game operations.
 */

public record FavouriteGameCommand(
        PlayerId playerId,
        GameId gameId
) {
}
