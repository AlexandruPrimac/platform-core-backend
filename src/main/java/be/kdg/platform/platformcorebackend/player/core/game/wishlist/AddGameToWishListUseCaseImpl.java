package be.kdg.platform.platformcorebackend.player.core.game.wishlist;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.AddGameToWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.addToWishlist.AddGameToWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case responsible for adding a game to a player's wishlist.
 *
 * <p>This use case performs the following steps:
 * <ul>
 *     <li>Validates the game exists in the catalog</li>
 *     <li>Loads the player's game library</li>
 *     <li>Adds the game to the wishlist via domain logic</li>
 *     <li>Persists the updated library</li>
 * </ul>
 *
 * <p>A {@link DomainException} is thrown when:
 * <ul>
 *     <li>The game does not exist in the catalog</li>
 *     <li>The player's library cannot be found</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddGameToWishListUseCaseImpl implements AddGameToWishListUseCase {

    private static final String CLASS_NAME = AddGameToWishListUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    /**
     * Adds a game to the wishlist of the player provided in the command.
     *
     * @param command contains the player ID and game ID to add to the wishlist
     * @throws DomainException if the catalog entry or player library cannot be found
     */
    @Override
    @Transactional
    public void addGameToWishList(AddGameToWishListCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[{}] Request to add game {} to wishlist for player {}",
                CLASS_NAME, gameId.id(), playerId.id());

        if (!loadGameCatalogPort.exists(gameId)) {
            log.debug("[{}] Game {} not found in catalog, aborting wishlist operation for player {}",
                    CLASS_NAME, gameId.id(), playerId.id());
            throw new DomainException("Game not found in catalog: " + gameId.id());
        }

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] Player game library not found for player {}",
                            CLASS_NAME, playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[{}] Loaded game library for player {}", CLASS_NAME, playerId.id());

        pgl.addToWishlist(gameId);

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[{}] Game {} added to wishlist for player {}",
                CLASS_NAME, gameId.id(), playerId.id());
    }
}
