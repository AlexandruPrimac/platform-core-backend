package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;

public record FriendshipId(Long id) {

    public FriendshipId {
        Objects.requireNonNull(id, "FriendshipId cannot be null");
    }

    public static FriendshipId of(Long id) {
        return new FriendshipId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}