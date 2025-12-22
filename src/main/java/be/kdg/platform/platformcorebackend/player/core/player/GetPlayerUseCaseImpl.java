package be.kdg.platform.platformcorebackend.player.core.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.player.GetPlayerUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case implementation for retrieving a player by their ID.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerUseCaseImpl implements GetPlayerUseCase {

    private static final String CLASS_NAME = GetPlayerUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerPort loadPlayerPort;

    @Override
    @Transactional
    public Player getPlayerById(UUID playerId) {
        log.debug("[{}] Fetching player with ID: {}", CLASS_NAME, playerId);

        Player player = loadPlayerPort.findById(new PlayerId(playerId))
                .orElseThrow(() -> new PlayerNotFoundException(playerId.toString()));

        log.debug("[{}] Successfully retrieved player {}", CLASS_NAME, playerId);
        return player;
    }
}
