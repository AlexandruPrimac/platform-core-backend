package be.kdg.platform.platformcorebackend.player.port.out.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;
import java.util.Optional;

/**
 * Load Player Port
 */
public interface LoadPlayerPort {
    Optional<Player> findByDisplayNameAndDiscriminator(String displayName, String discriminator);
    Optional<Player> findById(PlayerId playerId);
    List<Player> loadAllPlayers();
    List<Player> searchPlayers(String partialName);
}
