package be.kdg.platform.platformcorebackend.player.core.gameStats;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameStats.GetPlayerGameStatsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case implementation for retrieving player game statistics.
 * <p>
 * Supports multiple ordering options including most played games
 * and most playtime across all games for a player.
 */
@Service
@RequiredArgsConstructor
public class GetPlayerGameStatsUseCaseImpl implements GetPlayerGameStatsUseCase {

    /**
     * Ports
     */
    private final LoadPlayerGameStatsPort loadPort;

    @Override
    public List<PlayerGameStats> getAllStats(PlayerId playerId) {
        return loadPort.loadAllByPlayerId(playerId);
    }

    @Override
    public List<PlayerGameStats> getStatsByMostPlayed(PlayerId playerId) {
        return loadPort.loadAllByPlayerIdOrderByMostPlayed(playerId);
    }

    @Override
    public List<PlayerGameStats> getStatsByMostPlaytime(PlayerId playerId) {
        return loadPort.loadAllByPlayerIdOrderByMostPlaytime(playerId);
    }
}
