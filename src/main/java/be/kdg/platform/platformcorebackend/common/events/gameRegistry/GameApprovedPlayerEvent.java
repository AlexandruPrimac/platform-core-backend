package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain event published when a game is approved in the Game Registry.
 * <p>
 * Consumed by the Player bounded context to add the game to the player's game catalog.
 */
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