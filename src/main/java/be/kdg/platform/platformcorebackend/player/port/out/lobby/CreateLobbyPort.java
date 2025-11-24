package be.kdg.platform.platformcorebackend.player.port.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

public interface CreateLobbyPort {
    Lobby create(Lobby lobby);
}