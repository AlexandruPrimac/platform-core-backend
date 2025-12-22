package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;

/**
 * Input port (Use Case) for updating the lifecycle status of a registered game.
 * <p>
 * This operation is typically restricted to platform administrators.
 * </p>
 */
public interface UpdateGameStatusUseCase {
    /**
     * Updates the status of a game (e.g. enabling or disabling it).
     *
     * @param command the {@link UpdateGameStatusCommand} containing the game ID and new status
     * @return the updated {@link Game} aggregate
     * @throws IllegalArgumentException if the game does not exist
     */
    Game updateStatus(UpdateGameStatusCommand command);
}