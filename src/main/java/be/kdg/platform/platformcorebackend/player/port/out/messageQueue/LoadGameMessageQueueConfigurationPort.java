package be.kdg.platform.platformcorebackend.player.port.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.util.Optional;

public interface LoadGameMessageQueueConfigurationPort {
    Optional<GameMessageQueueConfiguration> findByGameId(GameId gameId);
}