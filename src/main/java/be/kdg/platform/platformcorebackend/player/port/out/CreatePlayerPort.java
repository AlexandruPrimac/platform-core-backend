package be.kdg.platform.platformcorebackend.player.port.out;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

/**
 * Create Player Port
 */
public interface CreatePlayerPort {
    void create(Player player);

}
