package be.kdg.platform.platformcorebackend.player.port.in.player.create;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

/**
 * Use case interface for create player operations.
 */
public interface CreatePlayerUseCase {
    Player createPlayer(CreatePlayerCommand command);
}
