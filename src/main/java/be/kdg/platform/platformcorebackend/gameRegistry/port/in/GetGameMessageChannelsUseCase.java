package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;

import java.util.UUID;

public interface GetGameMessageChannelsUseCase {
    GameMessageQueueConfiguration getByGameId(UUID gameId);
}