package be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a basket identifier.
 */
public record BasketId(UUID id) {

    public BasketId {
        Objects.requireNonNull(id, "BasketId cannot be null");
    }

    public static BasketId create() {
        return new BasketId(UUID.randomUUID());
    }

    public static BasketId from(String uuid) {
        return new BasketId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
