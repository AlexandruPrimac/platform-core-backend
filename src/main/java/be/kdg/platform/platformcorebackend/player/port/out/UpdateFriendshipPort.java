package be.kdg.platform.platformcorebackend.player.port.out;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;

public interface UpdateFriendshipPort {
    Friendship save(Friendship friendship);
    void delete(Friendship friendship);
}
