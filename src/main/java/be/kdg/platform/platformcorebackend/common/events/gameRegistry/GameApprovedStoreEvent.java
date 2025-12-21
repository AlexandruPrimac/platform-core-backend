package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain event published when a game is approved in the Game Registry.
 * <p>
 * Consumed by the Store bounded context to add the game to the store catalog.
 */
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