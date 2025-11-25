package be.kdg.platform.platformcorebackend.store.adapater.in.response;

import java.math.BigDecimal;

public record StoreCatalogResponse(
        String id,
        String developerId,
        String name,
        String description,
        String rules,
        String iconUrl,
        BigDecimal price,
        String genre
) {
}
