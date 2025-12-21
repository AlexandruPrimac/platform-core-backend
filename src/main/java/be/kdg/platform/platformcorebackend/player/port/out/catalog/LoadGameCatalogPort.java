package be.kdg.platform.platformcorebackend.player.port.out.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for load game catalog operations.
 */
public interface LoadGameCatalogPort {

    Optional<GameCatalogEntry> findById(GameId id);

    default boolean exists(GameId id) {
        return findById(id).isPresent();
    }
}
