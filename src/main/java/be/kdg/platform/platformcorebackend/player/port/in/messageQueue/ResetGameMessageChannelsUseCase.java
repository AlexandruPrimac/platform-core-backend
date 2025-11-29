package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import java.util.UUID;

public interface ResetGameMessageChannelsUseCase {
    void resetConfiguration(UUID gameId);
}