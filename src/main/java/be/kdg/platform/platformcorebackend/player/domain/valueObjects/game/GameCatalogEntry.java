package be.kdg.platform.platformcorebackend.player.domain.valueObjects.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Record representing game catalog entry.
 */
public record GameCatalogEntry(
        GameId id,
        String name,
        String description,
        String iconUrl,
        String hostUrl,
        BigDecimal price,
        String genre,
        String inboundChannel,
        String outboundChannel,
        Boolean externalAcl
) {
    public GameCatalogEntry {
        Objects.requireNonNull(id, "game id cannot be null");
        Objects.requireNonNull(name, "name cannot be null");
        Objects.requireNonNull(hostUrl, "hostUrl cannot be null");
        if (externalAcl == null) {
            externalAcl = false;
        }
    }
}
