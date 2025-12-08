package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.UpdateGameStatusCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.UpdateGameStatusUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of the {@link UpdateGameStatusUseCase}.
 * <p>
 * Handles the loading of the aggregate, invoking the status update logic,
 * and persisting the changes.
 * </p>
 */
@Service
public class UpdateGameStatusUseCaseImpl implements UpdateGameStatusUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateGameStatusUseCaseImpl.class);

    public static final String CLASS_NAME = UpdateGameStatusUseCaseImpl.class.getName();
    private final GameRegistryPort gameRegistryPort;

    // Explicit constructor replacing @RequiredArgsConstructor
    public UpdateGameStatusUseCaseImpl(GameRegistryPort gameRegistryPort) {
        this.gameRegistryPort = gameRegistryPort;
    }

    @Override
    @Transactional
    public Game updateStatus(UpdateGameStatusCommand command) {
        GameId gameId = new GameId(command.gameId());
        log.debug("[{}] Updating status for game {}", CLASS_NAME, gameId.id());

        Game game = gameRegistryPort.loadById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found: " + gameId.id()));

        // Delegate state change logic to the domain aggregate
        game.updateStatus(command.status());

        Game updatedGame = gameRegistryPort.save(game);

        log.info("[{}] Game {} status updated to {}", CLASS_NAME, gameId.id(), updatedGame.getStatus());
        return updatedGame;
    }
}