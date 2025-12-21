package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

/**
 * Record representing player id.
 */
public record PlayerId(UUID id) {

    public static String CLASS_NAME = PlayerId.class.getName();

    public PlayerId {
        Objects.requireNonNull(id, CLASS_NAME + " cannot be null");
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
