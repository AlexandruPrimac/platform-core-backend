package be.kdg.platform.platformcorebackend.player.port.in.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

import java.util.List;
import java.util.UUID;

/**
 * Use case interface for get friends use operations.
 */
public interface GetFriendsUseCase {
    List<Player> getFriends(UUID playerId);

    List<Friendship> getPendingRequests(UUID playerId);

    List<Friendship> getSentRequests(UUID playerId);
}