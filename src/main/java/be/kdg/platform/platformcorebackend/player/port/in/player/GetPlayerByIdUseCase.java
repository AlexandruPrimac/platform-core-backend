package be.kdg.platform.platformcorebackend.player.port.in.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

import java.util.UUID;

/**
 * Get Player by Id UseCase
 */
public interface GetPlayerByIdUseCase {
    Player getPlayerById(UUID playerId);
}
