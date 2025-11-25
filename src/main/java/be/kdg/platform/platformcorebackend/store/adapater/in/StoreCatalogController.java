package be.kdg.platform.platformcorebackend.store.adapater.in;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.StoreCatalogMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.StoreCatalogResponse;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog.GetAllGamesUseCase;
import be.kdg.platform.platformcorebackend.store.port.in.gamesCatalog.GetGameByIdUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/store/games")
@RequiredArgsConstructor
public class StoreCatalogController {

    private final GetAllGamesUseCase getAllGamesUseCase;
    private final GetGameByIdUseCase getGameByIdUseCase;

    @GetMapping
    public List<StoreCatalogResponse> getAllGames() {
        List<StoreCatalogEntry> games = getAllGamesUseCase.handle();
        return games.stream()
                .map(StoreCatalogMapper.INSTANCE::toResponse)
                .toList();
    }

    @GetMapping("/{gameId}")
    public StoreCatalogResponse getGameById(@PathVariable UUID gameId) {
        StoreCatalogEntry game = getGameByIdUseCase.handle(
                GameId.from(gameId.toString())
        );
        return StoreCatalogMapper.INSTANCE.toResponse(game);
    }
}
