package be.kdg.platform.platformcorebackend.player.port.out.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for load friendship operations.
 */
public interface LoadFriendshipPort {
    Optional<Friendship> findFriendshipBetween(PlayerId player1, PlayerId player2);
    List<Friendship> findByPlayerAndStatus(PlayerId playerId, FriendshipStatus status);
    List<Friendship> findPendingRequestsFor(PlayerId addresseeId);
    List<Friendship> findPendingRequestsFrom(PlayerId requesterId);

}
