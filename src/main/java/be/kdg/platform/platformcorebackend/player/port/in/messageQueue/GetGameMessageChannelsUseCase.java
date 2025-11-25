package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;

import java.util.UUID;

public interface GetGameMessageChannelsUseCase {
    GameMessageQueueConfiguration getByGameId(UUID gameId);
}