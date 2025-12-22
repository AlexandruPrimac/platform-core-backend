package be.kdg.platform.platformcorebackend.player.port.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;

/**
 * Port interface for create lobby operations.
 */
public interface CreateLobbyPort {
    Lobby create(Lobby lobby);
}