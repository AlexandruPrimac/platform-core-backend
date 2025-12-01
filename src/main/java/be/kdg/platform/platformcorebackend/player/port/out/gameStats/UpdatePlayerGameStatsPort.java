package be.kdg.platform.platformcorebackend.player.port.out.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameStats;

public interface UpdatePlayerGameStatsPort {

    void update(PlayerGameStats stats);
}
