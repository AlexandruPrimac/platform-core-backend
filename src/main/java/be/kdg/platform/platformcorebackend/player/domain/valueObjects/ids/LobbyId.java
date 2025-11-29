package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;


public record LobbyId(UUID id) {

    public LobbyId {
        Objects.requireNonNull(id, "LobbyId cannot be null");
    }

    public static LobbyId create() {
        return new LobbyId(UUID.randomUUID());
    }

    public static LobbyId from(String uuid) {
        return new LobbyId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
