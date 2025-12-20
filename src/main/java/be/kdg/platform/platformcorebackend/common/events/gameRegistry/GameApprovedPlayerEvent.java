package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GameApprovedPlayerEvent(
        UUID gameId,
        String name,
        String description,
        String rules,
        String genre,
        String iconUrl,
        String inboundChannel,
        String outboundChannel,
        BigDecimal price,
        Boolean externalAcl,
        String hostUrl,
        Instant occurredAt
) implements DomainEvent {
}