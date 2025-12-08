package be.kdg.platform.platformcorebackend.common.events.store;

import be.kdg.platform.platformcorebackend.common.events.DomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event published when a player successfully purchases a game.
 * This event is used to notify other modules (e.g., player module)
 * that a game has been bought and should be added to the player's library.
 */
public record PlayerGameBoughtEvent(
        UUID playerId,
        List<UUID> gameIds,
        Instant occurredAt
) implements DomainEvent {

    public static PlayerGameBoughtEvent of(UUID playerId, List<UUID> gameIds) {
        return new PlayerGameBoughtEvent(playerId, gameIds, Instant.now());
    }

    public static PlayerGameBoughtEvent of(UUID playerId, UUID gameId) {
        return new PlayerGameBoughtEvent(playerId, List.of(gameId), Instant.now());
    }
}
