package be.kdg.platform.platformcorebackend.gameRegistry.core.games;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register.RegisterGameCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register.RegisterGameUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link RegisterGameUseCase}.
 * Handles the creation and persistence of new games including their messaging configuration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterGameUseCaseImpl implements RegisterGameUseCase {

    private static final String CLASS_NAME = RegisterGameUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadGameRegistryPort gameRegistryPort;

    /**
     * Registers a new game on the platform.
     * <p>
     * This use case creates a new {@link Game} aggregate using the provided
     * registration details and persists it in the game registry. All domain
     * validation and invariants are enforced within the aggregate during creation.
     *
     * @param command the command containing all data required to register the game
     * @return the newly registered and persisted {@link Game}
     */
    @Override
    @Transactional
    public Game registerGame(RegisterGameCommand command) {
        log.debug("[{}] Processing game registration for developer {}", CLASS_NAME, command.developerId());

        // 1. Create Aggregate with all details including channels
        Game game = Game.register(
                new DeveloperId(command.developerId()),
                command.name(),
                command.description(),
                command.rules(),
                command.genre(),
                command.iconUrl(),
                command.price(),
                command.inboundChannel(),
                command.outboundChannel(),
                command.externalAcl(),
                command.hostUrl()
        );

        // 2. Persist
        Game savedGame = gameRegistryPort.save(game);

        log.info("[{}] Game '{}' registered successfully with ID {}",
                CLASS_NAME, savedGame.getName(), savedGame.getId());

        return savedGame;
    }
}