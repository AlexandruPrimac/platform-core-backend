package be.kdg.platform.platformcorebackend.gameRegistry.core.games;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameApprovedPlayerEvent;
import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameApprovedStoreEvent;
import be.kdg.platform.platformcorebackend.common.events.SpringDomainEventPublisher;
import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameDisabledStoreEvent;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update.UpdateGameStatusCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update.UpdateGameStatusUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Implementation of the {@link UpdateGameStatusUseCase}.
 * <p>
 * Handles the loading of the aggregate, invoking the status update logic,
 * persisting the changes, and publishing events for synchronization.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateGameStatusUseCaseImpl implements UpdateGameStatusUseCase {

    private static final String CLASS_NAME = UpdateGameStatusUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadGameRegistryPort gameRegistryPort;

    /// Events
    private final SpringDomainEventPublisher eventPublisher;

    /**
     * Updates the lifecycle status of a game.
     * <p>
     * This use case loads the {@link Game} aggregate, delegates the state transition
     * to the domain model, and persists the updated state. Depending on the new
     * status, integration events are published to synchronize other bounded contexts.
     * <p>
     * Side effects:
     * <ul>
     *     <li>If the status becomes {@link GameStatus#ACTIVE}, events are published
     *     to both the Store and Player bounded contexts.</li>
     *     <li>If the status becomes {@link GameStatus#DISABLED}, an event is published
     *     to the Store bounded context.</li>
     * </ul>
     *
     * @param command the command containing the game identifier and the new status
     * @return the updated {@link Game} aggregate
     * @throws IllegalArgumentException if the game does not exist
     */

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


        // If the game is now ACTIVE, publish an event so the Store Module can copy it.
        if (updatedGame.getStatus() == GameStatus.ACTIVE) {
            log.info("[{}] Game is ACTIVE. Publishing event to sync Store Catalog...", CLASS_NAME);

            /// Store BC
            GameApprovedStoreEvent event = new GameApprovedStoreEvent(
                    updatedGame.getId().id(),
                    updatedGame.getDeveloperId().id(),
                    updatedGame.getName(),
                    updatedGame.getDescription(),
                    updatedGame.getRules(),
                    updatedGame.getGenre(),
                    updatedGame.getPrice(),
                    updatedGame.getIconUrl(),
                    updatedGame.getExternalAcl(),
                    updatedGame.getHostUrl(),
                    Instant.now()
            );

            /// Player BC
            eventPublisher.publish(new GameApprovedPlayerEvent(
                    updatedGame.getId().id(),
                    updatedGame.getName(),
                    updatedGame.getDescription(),
                    updatedGame.getRules(),
                    updatedGame.getGenre(),
                    updatedGame.getIconUrl(),
                    updatedGame.getInboundChannel(),
                    updatedGame.getOutboundChannel(),
                    updatedGame.getPrice(),
                    updatedGame.getExternalAcl(),
                    updatedGame.getHostUrl(),
                    Instant.now()
            ));

            eventPublisher.publish(event);
        }

        if (updatedGame.getStatus() == GameStatus.DISABLED) {
            log.info("[{}] Game is DISABLED. Publishing event to sync Store Catalog...", CLASS_NAME);

            eventPublisher.publish(new GameDisabledStoreEvent(
                    updatedGame.getId().id(),
                    Instant.now()
            ));
        }

        return updatedGame;
    }
}