package be.kdg.platform.platformcorebackend.player.domain.port.in;

import be.kdg.platform.platformcorebackend.player.domain.model.Player;
import be.kdg.platform.platformcorebackend.player.domain.model.PlayerId;

import java.util.Optional;

public interface GetPlayerUseCase {
    Optional<Player> getById(PlayerId id);
}