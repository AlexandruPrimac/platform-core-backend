package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.response;

import java.util.UUID;

public record GameMessageQueueConfigurationResponse(
        UUID gameId,
        String inboundChannel,
        String outboundChannel
) { }