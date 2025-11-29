package be.kdg.platform.platformcorebackend.player.port.out.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadGameCatalogPort {

    List<GameCatalogEntry> findAll();

    Optional<GameCatalogEntry> findById(GameId id);

    List<GameCatalogEntry> findByNameContainingIgnoreCase(String partialName);

    default boolean exists(GameId id) {
        return findById(id).isPresent();
    }

    String findHostUrlById(GameId id);
}
