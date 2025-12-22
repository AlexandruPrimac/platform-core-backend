package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event published when a game is disabled in the Game Registry.
 * <p>
 * Consumed by the Store bounded context to remove the game from the store catalog.
 */
public record GameDisabledStoreEvent(
        UUID gameId,
        Instant occurredAt
) implements DomainEvent {}
