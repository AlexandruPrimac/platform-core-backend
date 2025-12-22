package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import java.util.Objects;

/**
 * Record representing friendship id.
 */
public record FriendshipId(Long id) {

    public static String CLASS_NAME = FriendshipId.class.getName();

    public FriendshipId {
        Objects.requireNonNull(id, CLASS_NAME + " cannot be null");
    }

    public static FriendshipId of(Long id) {
        return new FriendshipId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}