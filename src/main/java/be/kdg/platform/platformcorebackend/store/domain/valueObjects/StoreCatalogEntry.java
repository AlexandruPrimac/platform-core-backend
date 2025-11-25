package be.kdg.platform.platformcorebackend.store.domain.valueObjects;


import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.DeveloperId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;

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
