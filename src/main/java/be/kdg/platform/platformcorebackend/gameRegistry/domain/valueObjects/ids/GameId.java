package be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

// for now i just copied this over im not sure if there is a better way of doing this so we dont have duplicate code
// maybe with the package-info?? or we create a shared package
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
