package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;

public interface ConfigureGameMessageChannelsUseCase {
    GameCatalogEntry configureChannels(ConfigureGameMessageChannelsCommand command);
}