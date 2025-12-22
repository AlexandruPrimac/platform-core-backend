package be.kdg.platform.platformcorebackend.player.core.game.wishlist;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.removeFromWishlist.RemoveGameFromWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.removeFromWishlist.RemoveGameFromWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case responsible for removing a game from a player's wishlist.
 *
 * <p>This use case performs the following steps:
 * <ul>
 *     <li>Loads the player's game library</li>
 *     <li>Removes the specified game from the wishlist via domain logic</li>
 *     <li>Persists the updated library state</li>
 * </ul>
 *
 * <p>A {@link DomainException} is thrown when:
 * <ul>
 *     <li>The player's library cannot be found</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveGameFromWishListUseCaseImpl implements RemoveGameFromWishListUseCase {

    private static final String CLASS_NAME = RemoveGameFromWishListUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;

    /**
     * Removes a game from the wishlist of the player provided in the command.
     *
     * @param command contains the player ID and game ID to remove from the wishlist
     *
     * @throws DomainException if the player's library cannot be found
     */
    @Override
    @Transactional
    public void removeGameFromWishList(RemoveGameFromWishListCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[{}] Request to remove game {} from wishlist for player {}",
                CLASS_NAME, gameId.id(), playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] Player game library not found for player {}",
                            CLASS_NAME, playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[{}] Loaded game library for player {}", CLASS_NAME, playerId.id());

        pgl.removeFromWishlist(gameId);

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[{}] Game {} removed from wishlist for player {}",
                CLASS_NAME, gameId.id(), playerId.id());
    }

}
