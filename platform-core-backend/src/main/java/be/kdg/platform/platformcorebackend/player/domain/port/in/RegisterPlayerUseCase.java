package be.kdg.platform.platformcorebackend.player.domain.port.in;

import be.kdg.platform.platformcorebackend.player.domain.model.Player;

public interface RegisterPlayerUseCase {
    Player register(String username, String email);
}