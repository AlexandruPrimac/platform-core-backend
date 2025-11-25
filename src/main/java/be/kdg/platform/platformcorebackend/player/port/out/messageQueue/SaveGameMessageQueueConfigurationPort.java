package be.kdg.platform.platformcorebackend.player.port.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;

public interface SaveGameMessageQueueConfigurationPort {
    GameMessageQueueConfiguration save(GameMessageQueueConfiguration configuration);
}