package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.GetFavouriteGamesUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Use case that retrieves all favourite games of a player.
 *
 * <p>This use case:
 * <ul>
 *     <li>Loads the player's game library</li>
 *     <li>Extracts all favourite game IDs</li>
 *     <li>Fetches corresponding catalog entries for each favourite game</li>
 *     <li>Maps catalog entries to {@link PlayerGameView}</li>
 *     <li>Returns a {@link PlayerGamesView} containing all favourite games</li>
 * </ul>
 *
 * <p>Throws a {@link DomainException} if:
 * <ul>
 *     <li>The player's library cannot be found</li>
 *     <li>A favourite game cannot be found in the catalog</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetFavouriteGamesUseCaseImpl implements GetFavouriteGamesUseCase {

    private static final String CLASS_NAME = GetFavouriteGamesUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    /**
     * Retrieves the complete favourites list for the given player.
     *
     * <p>Steps:
     * <ol>
     *     <li>Load player's game library</li>
     *     <li>Extract favourite game IDs</li>
     *     <li>Look up each game in the catalog</li>
     *     <li>Map catalog entries to domain favourite view objects</li>
     * </ol>
     *
     * @param playerId the ID of the player whose favourites should be retrieved
     * @return a {@link PlayerGamesView} containing all favourite games
     *
     * @throws DomainException if the library is missing or if a catalog entry cannot be found
     */
    @Override
    @Transactional
    public PlayerGamesView getFavouriteGames(PlayerId playerId) {
        log.debug("[{}] Request to fetch favourite games for player {}", CLASS_NAME, playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] Player game library not found for player {}", CLASS_NAME, playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[{}] Loaded game library for player {}", CLASS_NAME, playerId.id());

        List<PlayerGameView> games = pgl.getFavourites().stream()
                .map(gameId -> {
                    GameCatalogEntry catalogEntry = loadGameCatalogPort.findById(gameId)
                            .orElseThrow(() -> new DomainException("Game not found in catalog: " + gameId.id()));

                    Instant purchasedAt = pgl.getEntries().get(gameId).getPurchasedAt();

                    return toFavouriteView(catalogEntry, purchasedAt);
                })
                .toList();

        log.debug("[{}] Retrieved {} favourite games for player {}",
                CLASS_NAME, games.size(), playerId.id());

        return new PlayerGamesView(games);
    }

    /**
     * Maps a {@link GameCatalogEntry} to a {@link PlayerGameView} for favourites.
     *
     * <p>Used internally to transform catalog entries into the domain favourite games view.
     *
     * @param entry       the catalog entry to map
     * @param purchasedAt the instant when the game was purchased by the player
     * @return a mapped {@link PlayerGameView}
     */
    private PlayerGameView toFavouriteView(GameCatalogEntry entry, Instant purchasedAt) {
        return new PlayerGameView(
                entry.id(),
                entry.name(),
                entry.description(),
                entry.iconUrl(),
                true,
                purchasedAt,
                entry.externalAcl()
        );
    }
}
