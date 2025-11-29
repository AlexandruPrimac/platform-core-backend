package be.kdg.platform.platformcorebackend.player.port.in.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

public interface CreatePlayerUseCase {
    Player createPlayer(CreatePlayerCommand command);
}
