package be.kdg.platform.platformcorebackend.player.core.game.favourite;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite.UnfavouriteGameCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.unfavourite.UnfavouriteGameUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case responsible for removing a game from a player's favourites.
 *
 * <p>This use case performs the following steps:
 * <ul>
 *     <li>Loads the player's game library</li>
 *     <li>Removes the favourite flag for the given game via domain logic</li>
 *     <li>Persists the updated library</li>
 * </ul>
 *
 * <p>A {@link DomainException} is thrown when:
 * <ul>
 *     <li>The player's library cannot be found</li>
 *     <li>The domain layer rejects the operation (e.g. game not owned or not favourited)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnfavouriteGameUseCaseImpl implements UnfavouriteGameUseCase {

    private static final String CLASS_NAME = UnfavouriteGameUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;

    /**
     * Removes the favourite flag for the given game in the player's library.
     *
     * @param command contains the player ID and game ID to unfavourite
     *
     * @throws DomainException if the player library cannot be found
     *                         or if the unfavourite operation violates domain rules
     */
    @Override
    @Transactional
    public void unfavouriteGame(UnfavouriteGameCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[{}] Request to unfavourite game {} for player {}",
                CLASS_NAME, gameId.id(), playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] Player game library not found for player {}",
                            CLASS_NAME, playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[{}] Loaded game library for player {}", CLASS_NAME, playerId.id());

        pgl.unmarkFavourite(gameId);

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[{}] Game {} unfavoured for player {}",
                CLASS_NAME, gameId.id(), playerId.id());
    }

}
