package be.kdg.platform.platformcorebackend.store.core.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog.GetAllGamesUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case implementation for retrieving a game from the store catalog by its ID.
 * Delegates loading to the {@link LoadStoreCatalogPort}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetAllGamesUseCaseImpl implements GetAllGamesUseCase {

    /// Ports
    private final LoadStoreCatalogPort loadStoreCatalogPort;

    @Override
    public List<StoreCatalogEntry> handle() {
        log.info("Fetching all games from store catalog");
        List<StoreCatalogEntry> games = loadStoreCatalogPort.findAllActive();
        log.info("Found {} games in catalog", games.size());
        return games;
    }
}
