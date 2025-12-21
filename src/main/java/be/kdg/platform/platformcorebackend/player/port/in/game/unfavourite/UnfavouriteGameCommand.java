package be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
/**
 * Command for unfavourite game operations.
 */

public record UnfavouriteGameCommand(
        PlayerId playerId,
        GameId gameId
) {
}
