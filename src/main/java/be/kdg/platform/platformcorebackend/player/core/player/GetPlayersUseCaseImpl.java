package be.kdg.platform.platformcorebackend.player.core.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.port.in.player.GetPlayersUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Use case implementation for retrieving all players.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayersUseCaseImpl implements GetPlayersUseCase {

    private static final String CLASS_NAME = GetPlayersUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerPort loadPlayerPort;

    @Override
    @Transactional
    public List<Player> getAllPlayers() {
        log.debug("[{}] Fetching all players...", CLASS_NAME);
        List<Player> players = loadPlayerPort.loadAllPlayers();
        log.debug("[{}] Retrieved {} players", CLASS_NAME, players.size());
        return players;
    }
}
