package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import java.util.UUID;

/**
 * Command for configuring the message-queue channels for a game.
 */
public record ConfigureGameMessageChannelsCommand(
        UUID gameId,
        String inboundChannel,
        String outboundChannel
) { }