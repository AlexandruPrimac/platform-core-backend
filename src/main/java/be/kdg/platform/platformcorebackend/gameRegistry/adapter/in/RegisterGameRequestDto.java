package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import java.math.BigDecimal;

public record RegisterGameRequestDto(
        String name,
        String description,
        String rules,
        String genre,
        String iconUrl,
        BigDecimal price,
        String inboundChannel,
        String outboundChannel
) {}