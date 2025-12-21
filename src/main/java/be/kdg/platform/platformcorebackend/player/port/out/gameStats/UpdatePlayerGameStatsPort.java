package be.kdg.platform.platformcorebackend.player.port.out.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;

/**
 * Port interface for update player game stats operations.
 */
public interface UpdatePlayerGameStatsPort {

    void update(PlayerGameStats stats);
}
