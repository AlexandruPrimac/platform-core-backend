package be.kdg.platform.platformcorebackend.gameRegistry.port.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;

public interface SaveGameMessageQueueConfigurationPort {
    GameMessageQueueConfiguration save(GameMessageQueueConfiguration configuration);
}