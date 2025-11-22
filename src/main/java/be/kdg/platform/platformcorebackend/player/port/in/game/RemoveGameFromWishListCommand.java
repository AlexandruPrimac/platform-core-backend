package be.kdg.platform.platformcorebackend.player.port.in.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

public record RemoveGameFromWishListCommand(
        PlayerId playerId,
        GameId gameId
) {
}
