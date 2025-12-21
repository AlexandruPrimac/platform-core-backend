package be.kdg.platform.platformcorebackend.player.adapter.in.events;

import be.kdg.platform.platformcorebackend.common.events.store.PlayerGameBoughtEvent;
import be.kdg.platform.platformcorebackend.player.adapter.in.GameMessageQueueConfigurationController;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddPurchasedGamesToLibraryCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddPurchasedGamesToLibraryUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Bridges PlayerGameBoughtEvent from the store module to the player module.
 * Converts the event to a command and delegates to the use case.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PlayerGameBoughtEventListener {

    private static final String CLASS_NAME = PlayerGameBoughtEventListener.class.getSimpleName();

    private final AddPurchasedGamesToLibraryUseCase addPurchasedGamesToLibraryUseCase;

    /**
     * Handles PlayerGameBoughtEvent from the store module.
     * <p>
     * This method acts as an adapter, converting the domain event into a command
     * and delegating to the appropriate use case for processing. This maintains
     * clean separation between modules and follows hexagonal architecture principles.
     *
     * @param event the event containing information about the game purchase (player ID, game IDs, timestamp)
     */
    @EventListener
    public void on(PlayerGameBoughtEvent event) {
        log.info("[{}] Received PlayerGameBoughtEvent for player {} with {} games",
                CLASS_NAME, event.playerId(), event.gameIds().size());

        // Convert event to command
        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                event.playerId(),
                event.gameIds(),
                event.occurredAt()
        );

        // Delegate to use case
        addPurchasedGamesToLibraryUseCase.handle(command);
    }
}
