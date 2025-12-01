package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.UpdateGameStatusCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.UpdateGameStatusUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of the {@link UpdateGameStatusUseCase}.
 * <p>
 * Handles the loading of the aggregate, invoking the status update logic,
 * and persisting the changes.
 * </p>
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateGameStatusUseCaseImpl implements UpdateGameStatusUseCase {

    public static final String CLASS_NAME = UpdateGameStatusUseCaseImpl.class.getName();
    private final GameRegistryPort gameRegistryPort;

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