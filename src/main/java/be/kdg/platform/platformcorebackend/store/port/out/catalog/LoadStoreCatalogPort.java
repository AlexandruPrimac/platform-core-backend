package be.kdg.platform.platformcorebackend.store.port.out.catalog;


import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

import java.util.List;
import java.util.Optional;
/**
 * Port interface for load store catalog operations.
 */
public interface LoadStoreCatalogPort {

    Optional<StoreCatalogEntry> findById(GameId id);

    default boolean exists(GameId id) {
        return findById(id).isPresent();
    }

    List<StoreCatalogEntry> findAllActive();

}
