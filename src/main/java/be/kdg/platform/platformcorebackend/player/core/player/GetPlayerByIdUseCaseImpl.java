package be.kdg.platform.platformcorebackend.player.core.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.player.GetPlayerByIdUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerByIdUseCaseImpl implements GetPlayerByIdUseCase {

    private final LoadPlayerPort loadPlayerPort;

    @Override
    @Transactional
    public Player getPlayerById(UUID playerId) {
        log.debug("[GetPlayerByIdUseCase] Fetching player with ID: {}", playerId);

        Player player = loadPlayerPort.findById(new PlayerId(playerId))
                .orElseThrow(() -> new PlayerNotFoundException(playerId.toString()));

        log.debug("[GetPlayerByIdUseCase] Successfully retrieved player {}", playerId);
        return player;
    }
}
