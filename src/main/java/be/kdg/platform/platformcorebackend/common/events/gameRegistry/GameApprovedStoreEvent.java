package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GameApprovedStoreEvent(
        UUID gameId,
        UUID developerId,
        String name,
        String description,
        String rules,
        String genre,
        BigDecimal price,
        String iconUrl,
        Boolean externalAcl,
        String hostUrl,
        Instant occurredAt
) implements DomainEvent {
}