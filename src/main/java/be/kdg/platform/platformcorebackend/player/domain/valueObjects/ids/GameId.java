package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

/**
 * Record representing game id.
 */
public record GameId(UUID id) {

    public static String CLASS_NAME = GameId.class.getName();


    public GameId {
        Objects.requireNonNull(id, CLASS_NAME + " cannot be null");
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
