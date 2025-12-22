package be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;

/**
 * Use case interface for configure game message channels use operations.
 */
public interface ConfigureGameMessageChannelsUseCase {
    GameCatalogEntry configureChannels(ConfigureGameMessageChannelsCommand command);
}