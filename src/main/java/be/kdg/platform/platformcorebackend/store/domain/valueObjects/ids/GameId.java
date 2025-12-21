package be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a game identifier in the store context.
 */
public record GameId(UUID id) {

    public GameId {
        Objects.requireNonNull(id, "GameId cannot be null");
    }

    public static GameId create() {
        return new GameId(UUID.randomUUID());
    }

    public static GameId from(String uuid) {
        return new GameId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
