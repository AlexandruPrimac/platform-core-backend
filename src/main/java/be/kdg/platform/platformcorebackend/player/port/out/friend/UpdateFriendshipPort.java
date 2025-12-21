package be.kdg.platform.platformcorebackend.player.port.out.friend;

import be.kdg.platform.platformcorebackend.player.domain.entities.Friendship;

/**
 * Port interface for update friendship operations.
 */
public interface UpdateFriendshipPort {
    Friendship save(Friendship friendship);
    void delete(Friendship friendship);
}
