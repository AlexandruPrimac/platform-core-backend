package be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;

public interface GetGameByIdUseCase {
    StoreCatalogEntry handle(GameId gameId);
}
