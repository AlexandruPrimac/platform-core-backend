package be.kdg.platform.platformcorebackend.player.core.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.friend.GetFriendsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.friend.LoadFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Use case implementation for retrieving a player's friends and friend requests.
 * <p>
 * Provides read-only access to friendship data including accepted friends,
 * pending incoming requests, and sent outgoing requests.
 */
@Service
public class GetFriendsUseCaseImpl implements GetFriendsUseCase {

    /**
     * Ports
     */
    private final LoadFriendshipPort loadFriendshipPort;
    private final LoadPlayerPort loadPlayerPort;

    public GetFriendsUseCaseImpl(LoadFriendshipPort loadFriendshipPort, LoadPlayerPort loadPlayerPort) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.loadPlayerPort = loadPlayerPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getFriends(UUID playerId) {
        PlayerId pid = new PlayerId(playerId);
        List<Friendship> friendships = loadFriendshipPort.findByPlayerAndStatus(pid, FriendshipStatus.ACCEPTED);

        List<PlayerId> friendIds = friendships.stream()
                .map(f -> f.getRequesterId().equals(pid) ? f.getAddresseeId() : f.getRequesterId())
                .toList();

        return friendIds.stream()
                .map(id -> loadPlayerPort.findById(id))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> getPendingRequests(UUID playerId) {
        return loadFriendshipPort.findPendingRequestsFor(new PlayerId(playerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> getSentRequests(UUID playerId) {
        return loadFriendshipPort.findPendingRequestsFrom(new PlayerId(playerId));
    }
}