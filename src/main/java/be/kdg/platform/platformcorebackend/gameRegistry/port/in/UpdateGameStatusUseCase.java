package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;

/**
 * Use Case for admin to change a game's status (e.g. Disable/Enable).
 */
public interface UpdateGameStatusUseCase {
    Game updateStatus(UpdateGameStatusCommand command);
}