package be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels;

import java.util.UUID;

/**
 * Command for configuring the message-queue channels for a game.
 */
public record ConfigureGameMessageChannelsCommand(
        UUID gameId,
        String inboundChannel,
        String outboundChannel
) { }