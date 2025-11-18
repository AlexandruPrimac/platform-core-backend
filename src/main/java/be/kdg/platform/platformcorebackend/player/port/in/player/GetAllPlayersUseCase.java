package be.kdg.platform.platformcorebackend.player.port.in.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

import java.util.List;

/**
 * Get all Players UseCase
 */
public interface GetAllPlayersUseCase {
    List<Player> getAllPlayers();
}
