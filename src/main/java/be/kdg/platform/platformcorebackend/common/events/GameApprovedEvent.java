package be.kdg.platform.platformcorebackend.common.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GameApprovedEvent(
        UUID gameId,
        UUID developerId,
        String name,
        String description,
        String rules,
        String genre,
        BigDecimal price,
        String iconUrl,
        Instant occurredAt
) implements DomainEvent {
}