package be.kdg.platform.platformcorebackend.common.events;

import java.time.Instant;

/**
 * Base interface for all domain events.
 * Each event represents something that has already happened in the domain.
 */
public interface DomainEvent {

    Instant occurredAt();
}
