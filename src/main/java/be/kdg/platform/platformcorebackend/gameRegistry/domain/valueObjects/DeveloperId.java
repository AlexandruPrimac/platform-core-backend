package be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Strongly typed Value Object for Developer Identifier.
 */
public record DeveloperId(UUID id) {
    public DeveloperId {
        Objects.requireNonNull(id, "DeveloperId cannot be null");
    }

    public static DeveloperId from(String id) {
        return new DeveloperId(UUID.fromString(id));
    }

    public static DeveloperId from(UUID id) {
        return new DeveloperId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}