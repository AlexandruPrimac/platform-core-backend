package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body used by the admin to configure channels for a game.
 */
public record ConfigureGameMessageChannelsRequest(
        @NotBlank String inboundChannel,
        @NotBlank String outboundChannel
) { }