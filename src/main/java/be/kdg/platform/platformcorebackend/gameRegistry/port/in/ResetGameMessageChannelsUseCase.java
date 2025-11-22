package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import java.util.UUID;

public interface ResetGameMessageChannelsUseCase {
    void resetConfiguration(UUID gameId);
}