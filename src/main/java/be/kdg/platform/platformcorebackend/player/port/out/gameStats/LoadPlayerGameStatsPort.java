package be.kdg.platform.platformcorebackend.player.port.out.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for load player game stats operations.
 */
public interface LoadPlayerGameStatsPort {

    Optional<PlayerGameStats> loadByPlayerIdAndGameId(PlayerId playerId, GameId gameId);

    List<PlayerGameStats> loadAllByPlayerId(PlayerId playerId);

    List<PlayerGameStats> loadAllByPlayerIdOrderByMostPlayed(PlayerId playerId);

    List<PlayerGameStats> loadAllByPlayerIdOrderByMostPlaytime(PlayerId playerId);
}
