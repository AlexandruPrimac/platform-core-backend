package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record GameResponse(
        UUID id,
        UUID developerId,
        String name,
        String description,
        String rules,
        String genre,
        String iconUrl,
        BigDecimal price,
        GameStatus status,
        String inboundChannel,
        String outboundChannel
) {}