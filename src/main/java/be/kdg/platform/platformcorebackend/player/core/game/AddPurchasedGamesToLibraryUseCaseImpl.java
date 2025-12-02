package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.GameMessageQueueConfigurationController;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddPurchasedGamesToLibraryCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddPurchasedGamesToLibraryUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.CreatePlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case implementation for adding purchased games to a player's library.
 * Loads or creates the player's library, adds the games, and persists the changes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddPurchasedGamesToLibraryUseCaseImpl implements AddPurchasedGamesToLibraryUseCase {

    public static final String CLASS_NAME = AddPurchasedGamesToLibraryUseCaseImpl.class.getName();


    private final LoadPlayerLibraryPort loadLibraryPort;
    private final UpdatePlayerLibraryPort updateLibraryPort;
    private final CreatePlayerLibraryPort createLibraryPort;

    /**
     * Handles the command to add purchased games to a player's library.
     * <p>
     * This method loads the player's existing library (or creates a new one if it doesn't exist),
     * adds all purchased games with their purchase timestamp, and persists the changes.
     * Each game is marked as owned in the library.
     *
     * @param command the command containing player ID, game IDs, and purchase timestamp
     */
    @Override
    @Transactional
    public void handle(AddPurchasedGamesToLibraryCommand command) {
        log.info("[{}] Adding {} purchased games to player {}'s library",
                CLASS_NAME, command.gameIds().size(), command.playerId());

        PlayerId playerId = new PlayerId(command.playerId());

        // Load or create player's library
        PlayerGameLibrary library = loadLibraryPort.loadLibrary(playerId)
                .orElseGet(() -> {
                    log.debug("[{}] Creating new library for player {}", CLASS_NAME, command.playerId());
                    createLibraryPort.createLibrary(playerId);
                    return new PlayerGameLibrary(playerId);
                });

        // Add all purchased games to the library
        command.gameIds().forEach(gameId -> {
            GameId domainGameId = new GameId(gameId);
            library.addOwnedGame(domainGameId, command.purchasedAt());
            log.debug("[{}] Added game {} to player {}'s library", CLASS_NAME, gameId, command.playerId());
        });

        // Save the updated library
        updateLibraryPort.updateLibrary(library);

        log.info("[{}] Successfully added {} games to player {}'s library",
                CLASS_NAME, command.gameIds().size(), command.playerId());
    }
}
