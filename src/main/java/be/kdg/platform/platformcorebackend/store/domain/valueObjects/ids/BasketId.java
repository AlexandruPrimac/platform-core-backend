package be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids;

import java.util.UUID;

public record BasketId(UUID id) {
    public static BasketId create() {
        return new BasketId(UUID.randomUUID());
    }
}
