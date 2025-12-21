package be.kdg.platform.platformcorebackend.player.domain.valueObjects.player;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.time.Instant;

/**
 * Record representing player game view.
 */
public record PlayerGameView(
        GameId gameId,
        String name,
        String description,
        String iconUrl,
        boolean favourite,
        Instant purchasedAt,
        Boolean externalAcl
) {
}