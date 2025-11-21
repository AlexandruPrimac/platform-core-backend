package be.kdg.platform.platformcorebackend.player.domain.valueObjects;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;
import java.util.Objects;

public record GameCatalogEntry(
        GameId id,
        String name,
        String description,
        String iconUrl,
        BigDecimal price,
        String genre
) {
    public GameCatalogEntry {
        Objects.requireNonNull(id, "game id cannot be null");
        Objects.requireNonNull(name, "name cannot be null");
    }
}
