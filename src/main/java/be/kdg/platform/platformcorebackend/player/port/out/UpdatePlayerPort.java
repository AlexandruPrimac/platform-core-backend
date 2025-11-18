package be.kdg.platform.platformcorebackend.player.port.out;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Optional;

/**
 * Update Player Port
 */
public interface UpdatePlayerPort {

    Optional<Player> findById(PlayerId id);

    void update (Player player);
}
