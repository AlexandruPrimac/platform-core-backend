package be.kdg.platform.platformcorebackend.player.port.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

public interface DeleteGameMessageQueueConfigurationPort {
    void deleteByGameId(GameId gameId);
}
