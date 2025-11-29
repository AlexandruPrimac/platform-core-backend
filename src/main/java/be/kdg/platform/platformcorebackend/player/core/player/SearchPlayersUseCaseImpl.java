package be.kdg.platform.platformcorebackend.player.core.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.port.in.player.SearchPlayersUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchPlayersUseCaseImpl implements SearchPlayersUseCase {

    private final LoadPlayerPort loadPlayerPort;

    @Override
    @Transactional(readOnly = true)
    public List<Player> searchPlayers(String query) {
        log.debug("Searching players with query: {}", query);
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return loadPlayerPort.searchPlayers(query);
    }
}