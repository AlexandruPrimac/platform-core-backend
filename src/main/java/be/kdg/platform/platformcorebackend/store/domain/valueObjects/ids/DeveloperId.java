package be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

public record DeveloperId(UUID id) {
    public DeveloperId {
        Objects.requireNonNull(id, "Developer id cannot be null");
    }
}
