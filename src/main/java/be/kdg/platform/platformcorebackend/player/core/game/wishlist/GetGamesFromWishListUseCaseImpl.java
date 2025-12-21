package be.kdg.platform.platformcorebackend.player.core.game.wishlist;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.GetGamesFromWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case that retrieves all games from a player's wishlist.
 *
 * <p>This use case:
 * <ul>
 *     <li>Loads the player's game library</li>
 *     <li>Extracts all wishlist entries</li>
 *     <li>Fetches corresponding catalog entries for each wishlist game</li>
 *     <li>Maps catalog entries to {@link PlayerWishlistGameView}</li>
 *     <li>Returns a {@link PlayerWishlistView} containing all wishlist items</li>
 * </ul>
 *
 * <p>Throws a {@link DomainException} if:
 * <ul>
 *     <li>The player's library cannot be found</li>
 *     <li>A wishlist game cannot be found in the catalog</li>
 * </ul>
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class GetGamesFromWishListUseCaseImpl implements GetGamesFromWishListUseCase {

    private static final String CLASS_NAME = GetGamesFromWishListUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    /**
     * Retrieves the complete wishlist for the given player.
     *
     * <p>Steps:
     * <ol>
     *     <li>Load player's game library</li>
     *     <li>Extract wishlist game IDs</li>
     *     <li>Look up each game in the catalog</li>
     *     <li>Map catalog entries to domain wishlist view objects</li>
     * </ol>
     *
     * @param playerId the ID of the player whose wishlist should be retrieved
     * @return a {@link PlayerWishlistView} containing all wishlist games
     *
     * @throws DomainException if the library is missing or if a catalog entry cannot be found
     */
    @Override
    @Transactional
    public PlayerWishlistView getGamesFromWishList(PlayerId playerId) {
        log.debug("[{}] Request to fetch wishlist for player {}", CLASS_NAME, playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] Player game library not found for player {}",
                            CLASS_NAME, playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[{}] Loaded game library for player {}", CLASS_NAME, playerId.id());

        List<PlayerWishlistGameView> games = pgl.getWishlist().stream()
                .map(GameId -> loadGameCatalogPort.findById(GameId)
                        .map(this::toWishlistView)
                        .orElseThrow(() -> new DomainException("Game not found in catalog: " + GameId))
                )
                .toList();

        log.debug("[{}] Retrieved {} wishlist games for player {}",
                CLASS_NAME, games.size(), playerId.id());

        return new PlayerWishlistView(playerId, games);
    }

    /**
     * Maps a {@link GameCatalogEntry} to a {@link PlayerWishlistGameView}.
     *
     * <p>Used internally to transform catalog entries into the domain wishlist view.
     *
     * @param entry the catalog entry to map
     * @return a mapped {@link PlayerWishlistGameView}
     */
    private PlayerWishlistGameView toWishlistView(GameCatalogEntry entry) {
        return new PlayerWishlistGameView(
                entry.id(),
                entry.name(),
                entry.description(),
                entry.iconUrl(),
                entry.price()
        );
    }
}
