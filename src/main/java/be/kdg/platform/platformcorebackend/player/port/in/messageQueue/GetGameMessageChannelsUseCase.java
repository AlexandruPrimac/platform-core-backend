package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;

import java.util.UUID;

/**
 * Use case interface for get game message channels use operations.
 */
public interface GetGameMessageChannelsUseCase {
    GameCatalogEntry getByGameId(UUID gameId);
}