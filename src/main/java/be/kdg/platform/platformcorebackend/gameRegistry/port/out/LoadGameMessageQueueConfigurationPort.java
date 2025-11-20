package be.kdg.platform.platformcorebackend.gameRegistry.port.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.ids.GameId;

import java.util.Optional;

public interface LoadGameMessageQueueConfigurationPort {
    Optional<GameMessageQueueConfiguration> findByGameId(GameId gameId);
}