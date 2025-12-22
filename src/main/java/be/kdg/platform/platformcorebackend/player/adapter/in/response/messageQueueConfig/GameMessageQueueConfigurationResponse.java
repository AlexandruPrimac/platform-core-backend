package be.kdg.platform.platformcorebackend.player.adapter.in.response.messageQueueConfig;

import java.util.UUID;

/**
 * Response DTO for game message queue configuration operations.
 */
public record GameMessageQueueConfigurationResponse(
        UUID gameId,
        String inboundChannel,
        String outboundChannel
) {
}