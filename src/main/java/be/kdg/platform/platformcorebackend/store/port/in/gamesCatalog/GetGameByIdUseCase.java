package be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
/**
 * Use case interface for get game by id use operations.
 */
public interface GetGameByIdUseCase {
    StoreCatalogEntry handle(GameId gameId);
}
