package be.kdg.platform.platformcorebackend.player.domain.entities;

import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.FriendshipId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain class for friendship.
 *
 * Has identity based on involved players
 *
 * Lifecycle matters (created / accepted / removed)
 */
@Slf4j
@Getter
public class Friendship {

    private final FriendshipId id;
    private final PlayerId requesterId;
    private final PlayerId addresseeId;
    private FriendshipStatus status;
    private final LocalDateTime createdAt;

    public Friendship(FriendshipId id,
                      PlayerId requesterId,
                      PlayerId addresseeId,
                      FriendshipStatus status,
                      LocalDateTime createdAt) {

        this.id = id;
        this.requesterId = Objects.requireNonNull(requesterId, "requesterId cannot be null");
        this.addresseeId = Objects.requireNonNull(addresseeId, "addresseeId cannot be null");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
    }

    public static Friendship pending(PlayerId requesterId, PlayerId addresseeId) {
        return new Friendship(null, requesterId, addresseeId, FriendshipStatus.PENDING, LocalDateTime.now());
    }

    public void accept() {
        if (status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Only pending friendships can be accepted.");
        }
        this.status = FriendshipStatus.ACCEPTED;
    }
}
