package be.kdg.platform.platformcorebackend.gameRegistry.port.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.ids.GameId;

public interface DeleteGameMessageQueueConfigurationPort {
    void deleteByGameId(GameId gameId);
}
