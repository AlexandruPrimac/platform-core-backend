package be.kdg.platform.platformcorebackend.store.core.gamesCatalog;

import be.kdg.platform.platformcorebackend.store.domain.exceptions.GameNotFoundException;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog.GetGameByIdUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetGameByIdUseCaseImpl implements GetGameByIdUseCase {

    private final LoadStoreCatalogPort loadStoreCatalogPort;

    @Override
    public StoreCatalogEntry handle(GameId gameId) {
        log.info("Fetching game with id: {}", gameId);
        return loadStoreCatalogPort.findById(gameId)
                .orElseThrow(() -> {
                    log.error("Game not found: {}", gameId);
                    return new GameNotFoundException("Game not found: " + gameId.id());
                });
    }
}
