package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import java.math.BigDecimal;

/**
 * Request DTO for registering a new game in the Game Registry.
 */
public record RegisterGameRequestDto(
        String name,
        String description,
        String rules,
        String genre,
        String iconUrl,
        BigDecimal price,
        String inboundChannel,
        String outboundChannel,
        Boolean externalAcl,
        String hostUrl
) {}