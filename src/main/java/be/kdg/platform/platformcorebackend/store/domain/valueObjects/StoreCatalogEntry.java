package be.kdg.platform.platformcorebackend.store.domain.valueObjects;


import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.DeveloperId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;

/**
 * Represents a catalog entry for a game available in the store.
 * Contains metadata, pricing, and descriptive information displayed to users.
 *
 * @param id          unique identifier of the game
 * @param developerId identifier of the game's developer
 * @param name        display name of the game
 * @param description short game description shown in the catalog
 * @param rules       game rules or instructions
 * @param iconUrl     URL to the game's icon or cover image
 * @param price       purchase price of the game
 * @param genre       primary genre or category of the game
 */
public record StoreCatalogEntry(
        GameId id,
        DeveloperId developerId,
        String name,
        String description,
        String rules,
        String iconUrl,
        BigDecimal price,
        String genre
) {
}
