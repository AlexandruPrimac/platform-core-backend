package be.kdg.platform.platformcorebackend.store.core.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.exceptions.GameNotFoundException;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog.GetGameByIdUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for retrieving a game from the store catalog by its ID.
 * Delegates loading to the {@link LoadStoreCatalogPort}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetGameByIdUseCaseImpl implements GetGameByIdUseCase {

    private static final String CLASS_NAME = GetGameByIdUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadStoreCatalogPort loadStoreCatalogPort;

    /**
     * Retrieves a catalog entry for the given game ID.
     *
     * @param gameId the identifier of the game to retrieve
     * @return the matching {@link StoreCatalogEntry}
     * @throws GameNotFoundException if no catalog entry exists for the ID
     */
    @Override
    public StoreCatalogEntry handle(GameId gameId) {
        log.info("[{}] Fetching game with id {}", CLASS_NAME, gameId);

        return loadStoreCatalogPort.findById(gameId)
                .map(entry -> {
                    log.debug("[{}] Found game {} in catalog (name={}, price={})",
                            CLASS_NAME, gameId, entry.name(), entry.price());
                    return entry;
                })
                .orElseThrow(() -> {
                    log.error("[{}] Game not found: {}", CLASS_NAME, gameId);
                    return new GameNotFoundException("Game not found: " + gameId.id());
                });
    }
}

