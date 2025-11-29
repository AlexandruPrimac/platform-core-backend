package be.kdg.platform.platformcorebackend.player.port.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

public interface UpdateLobbyPort {
    Lobby update(Lobby lobby);
}
