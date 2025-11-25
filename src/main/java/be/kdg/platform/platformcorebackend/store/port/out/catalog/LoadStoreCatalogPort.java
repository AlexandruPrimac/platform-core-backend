package be.kdg.platform.platformcorebackend.store.port.out.catalog;


import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadStoreCatalogPort {

    List<StoreCatalogEntry> findAll();

    Optional<StoreCatalogEntry> findById(GameId id);

    List<StoreCatalogEntry> findByNameContainingIgnoreCase(String partialName);

    default boolean exists(GameId id) {
        return findById(id).isPresent();
    }

}
