package be.kdg.platform.platformcorebackend.player.port.out.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

/**
 * Create Player Port
 */
public interface CreatePlayerPort {
    Player create(Player player);

}
