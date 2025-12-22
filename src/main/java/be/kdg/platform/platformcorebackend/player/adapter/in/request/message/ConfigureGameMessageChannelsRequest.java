package be.kdg.platform.platformcorebackend.player.adapter.in.request.message;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body used by the admin to configure channels for a game.
 */
public record ConfigureGameMessageChannelsRequest(
        @NotBlank String inboundChannel,
        @NotBlank String outboundChannel
) { }