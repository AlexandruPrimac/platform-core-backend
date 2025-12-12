package be.kdg.platform.platformcorebackend.common.events.gameRegistry;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GameDisabledStoreEvent(
        UUID gameId,
        Instant occurredAt
) implements DomainEvent {}
