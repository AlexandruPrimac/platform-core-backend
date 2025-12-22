package be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;

import java.util.List;
/**
 * Use case interface for get all games use operations.
 */

public interface GetAllGamesUseCase {
    List<StoreCatalogEntry> handle();
}
