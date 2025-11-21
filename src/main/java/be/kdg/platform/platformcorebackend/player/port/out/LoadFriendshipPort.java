package be.kdg.platform.platformcorebackend.player.port.out;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Optional;

public interface LoadFriendshipPort {
    Optional<Friendship> findFriendshipBetween(PlayerId player1, PlayerId player2);
}
