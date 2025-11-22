package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.FavouriteGameCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.FavouriteGameUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for marking a game as a favourite for a player.
 * <p>
 * This service loads the player's game library, verifies that it exists,
 * and delegates to the domain model to mark the specified game as favourite.
 * Domain rules enforce that a player can only favourite a game they own.
 * <p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavouriteGameUseCaseImpl implements FavouriteGameUseCase {

    /**
     * Ports
     */
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;


    /**
     * Marks a game as a favourite for a given player.
     * <p>
     * This use case ensures that the player owns the game before marking it
     * as a favourite. If the player's game library cannot be found, or if the
     * game is not owned, a {@link DomainException} is thrown by the domain layer.
     *
     * @param command the command containing the {@link PlayerId} and {@link GameId}
     *                representing which player wants to favourite which game
     * @throws DomainException if the player does not have a game library or does not own the game
     */
    @Override
    public void favouriteGame(FavouriteGameCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[FavoriteGameUseCaseImpl] Request received to favourite game {} for player {}",
                gameId.id(), playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[FavoriteGameUseCaseImpl] Player game library not found for player {}",
                            playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[FavoriteGameUseCaseImpl] Player library loaded. Attempting to mark game {} as favourite",
                gameId.id());

        pgl.markFavourite(gameId);

        log.debug("[FavoriteGameUseCaseImpl] Game {} successfully marked as favourite for player {}",
                gameId.id(), playerId.id());

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[FavoriteGameUseCaseImpl] Player game library updated in persistence layer for player {}",
                playerId.id());
    }
}
