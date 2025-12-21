package be.kdg.platform.platformcorebackend.player.port.in.messageQueue;

import java.util.UUID;

/**
 * Use case interface for reset game message channels use operations.
 */
public interface ResetGameMessageChannelsUseCase {
    void resetConfiguration(UUID gameId);
}