package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;

public interface ConfigureGameMessageChannelsUseCase {
    GameMessageQueueConfiguration configureChannels(ConfigureGameMessageChannelsCommand command);
}