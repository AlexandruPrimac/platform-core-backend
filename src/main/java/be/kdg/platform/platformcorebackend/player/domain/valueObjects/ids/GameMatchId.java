package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

/**
 * Record representing game match id.
 */
public record GameMatchId(UUID id) {

    public static String CLASS_NAME = GameMatchId.class.getName();

    public GameMatchId {
        Objects.requireNonNull(id, CLASS_NAME + " cannot be null");
    }

    public static GameMatchId create() {
        return new GameMatchId(UUID.randomUUID());
    }

    public static GameMatchId from(String uuid) {
        return new GameMatchId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
