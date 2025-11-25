package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.util.UUID;

public record GameMessageQueueConfigurationResponse(
        UUID gameId,
        String inboundChannel,
        String outboundChannel
) { }