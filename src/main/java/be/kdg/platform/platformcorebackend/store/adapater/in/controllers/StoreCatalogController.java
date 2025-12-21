package be.kdg.platform.platformcorebackend.store.adapater.in.controllers;

import be.kdg.platform.platformcorebackend.store.adapater.in.mapper.StoreCatalogMapper;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.storeCatalog.StoreCatalogResponse;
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

/**
 * REST controller exposing read-only access to the store catalog.
 * Allows clients to retrieve all available games or a single game by ID.
 */
@Slf4j
@RestController
@RequestMapping("/api/store/games")
@RequiredArgsConstructor
public class StoreCatalogController {

    private static final String CLASS_NAME = StoreCatalogController.class.getSimpleName();

    /// UseCase
    private final GetAllGamesUseCase getAllGamesUseCase;
    private final GetGameByIdUseCase getGameByIdUseCase;

    /**
     * Retrieves all games from the store catalog.
     *
     * @return list of game DTOs representing the full catalog
     */
    @GetMapping
    public List<StoreCatalogResponse> getAllGames() {
        log.info("[{}] Request received: fetch all catalog games", CLASS_NAME);

        List<StoreCatalogEntry> games = getAllGamesUseCase.handle();

        log.debug("[{}] Fetched {} games from catalog", CLASS_NAME, games.size());

        return games.stream()
                .map(StoreCatalogMapper.INSTANCE::toResponse)
                .toList();
    }

    /**
     * Retrieves a single game by its ID.
     *
     * @param gameId the UUID of the game to fetch
     * @return the corresponding game DTO
     */
    @GetMapping("/{gameId}")
    public StoreCatalogResponse getGameById(@PathVariable UUID gameId) {
        log.info("[{}] Request received: fetch game {}", CLASS_NAME, gameId);

        StoreCatalogEntry game = getGameByIdUseCase.handle(
                GameId.from(gameId.toString())
        );

        log.debug("[{}] Game {} retrieved: name='{}', price={}", CLASS_NAME,
                gameId, game.name(), game.price());

        return StoreCatalogMapper.INSTANCE.toResponse(game);
    }
}

