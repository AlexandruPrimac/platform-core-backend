package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;

import java.util.UUID;

public interface GetGameMessageChannelsUseCase {
    GameCatalogEntry getByGameId(UUID gameId);
}