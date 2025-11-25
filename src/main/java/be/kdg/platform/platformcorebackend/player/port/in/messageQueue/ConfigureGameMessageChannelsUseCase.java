package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;

public interface ConfigureGameMessageChannelsUseCase {
    GameMessageQueueConfiguration configureChannels(ConfigureGameMessageChannelsCommand command);
}