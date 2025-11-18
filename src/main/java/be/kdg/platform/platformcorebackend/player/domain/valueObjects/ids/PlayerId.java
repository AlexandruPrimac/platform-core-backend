package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;


public record PlayerId(UUID id) {

    public PlayerId {
        Objects.requireNonNull(id, "PlayerId cannot be null");
    }

    public static PlayerId create() {
        return new PlayerId(UUID.randomUUID());
    }

    public static PlayerId from(String uuid) {
        return new PlayerId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
