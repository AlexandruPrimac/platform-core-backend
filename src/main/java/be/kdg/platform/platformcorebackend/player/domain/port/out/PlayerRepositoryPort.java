package be.kdg.platform.platformcorebackend.player.domain.port.out;

import be.kdg.platform.platformcorebackend.player.domain.model.Player;
import be.kdg.platform.platformcorebackend.player.domain.model.PlayerId;

import java.util.Optional;

public interface PlayerRepositoryPort {
    Player save(Player player);
    Optional<Player> findById(PlayerId id);
}