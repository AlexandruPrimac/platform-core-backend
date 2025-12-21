package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;

/**
 * Use Case interface for registering a new game.
 * Rule 1: One UseCase per Action.
 */
public interface RegisterGameUseCase {
    /**
     * Registers a game in the platform.
     *
     * @param command data required for registration
     * @return the registered Game
     */
    Game registerGame(RegisterGameCommand command);
}