package be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Strongly typed Value Object for Game Identifier in the Game Registry context.
 * <p>
 * Enforces Rule 2: All IDs are Strongly Typed Value Objects.
 * </p>
 */
public record GameId(UUID id) {
    public GameId {
        Objects.requireNonNull(id, "GameId cannot be null");
    }

    public static GameId create() {
        return new GameId(UUID.randomUUID());
    }

    public static GameId from(String id) {
        return new GameId(UUID.fromString(id));
    }

    public static GameId from(UUID id) {
        return new GameId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}