package be.kdg.platform.platformcorebackend.player.adapter.out.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.FriendshipId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.friend.LoadFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.friend.UpdateFriendshipPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Adapter for friendship jpa persistence.
 */
@Service
@RequiredArgsConstructor
public class FriendshipJpaAdapter implements LoadFriendshipPort, UpdateFriendshipPort {

    private final FriendshipJpaRepository repository;

    /**
     * Finds an existing friendship between two players, regardless of direction.
     *
     * @param player1 first player
     * @param player2 second player
     * @return an {@link Optional} containing the friendship if found, otherwise empty
     */
    @Override
    public Optional<Friendship> findFriendshipBetween(PlayerId player1, PlayerId player2) {
        return repository.findBetween(player1.id(), player2.id())
                .map(this::toDomain);
    }

    /**
     * Finds all friendships for a given player with a specific status.
     *
     * @param playerId the player whose friendships are queried
     * @param status   the friendship status to filter by
     * @return a list of matching friendships
     */
    @Override
    public List<Friendship> findByPlayerAndStatus(PlayerId playerId, FriendshipStatus status) {
        return repository.findAllByPlayerAndStatus(playerId.id(), status.name())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Finds all pending friendship requests addressed to a player.
     *
     * @param addresseeId the player receiving the requests
     * @return a list of pending friendship requests
     */
    @Override
    public List<Friendship> findPendingRequestsFor(PlayerId addresseeId) {
        return repository.findPendingByAddressee(addresseeId.id())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Saves or updates a {@link Friendship} aggregate.
     * <p>
     * If the friendship is newly created and does not yet have a creation timestamp,
     * the current time is assigned.
     *
     * @param friendship the friendship to persist
     * @return the persisted friendship aggregate
     */
    @Override
    @Transactional
    public Friendship save(Friendship friendship) {
        FriendshipJpaEntity entity = toEntity(friendship);
        if (entity.getCreatedAt() == null) entity.setCreatedAt(LocalDateTime.now());
        return toDomain(repository.save(entity));
    }

    /**
     * Finds all pending friendship requests sent by a player.
     *
     * @param requesterId the player who sent the requests
     * @return a list of pending outgoing friendship requests
     */
    @Override
    public List<Friendship> findPendingRequestsFrom(PlayerId requesterId) {
        return repository.findPendingByRequester(requesterId.id())
                .stream().map(this::toDomain).toList();
    }

    /**
     * Deletes a friendship from persistence.
     *
     * @param friendship the friendship to delete
     */
    @Override
    @Transactional
    public void delete(Friendship friendship) {
        if (friendship.getId() != null) {
            repository.deleteById(friendship.getId().id());
        }
    }

    /**
     * Converts a domain {@link Friendship} aggregate into a JPA entity.
     * <p>
     * Reflection is used to set the identifier when updating an existing friendship.
     *
     * @param friendship the domain aggregate
     * @return the corresponding JPA entity
     */
    private FriendshipJpaEntity toEntity(Friendship friendship) {
        FriendshipJpaEntity entity = new FriendshipJpaEntity();

        if (friendship.getId() != null) {
            try {
                var field = FriendshipJpaEntity.class.getDeclaredField("id");
                field.setAccessible(true);
                field.set(entity, friendship.getId().id());
            } catch (ReflectiveOperationException ignored) {
            }
        }

        entity.setRequesterId(friendship.getRequesterId().id());
        entity.setAddresseeId(friendship.getAddresseeId().id());
        entity.setStatus(friendship.getStatus().name());
        entity.setCreatedAt(friendship.getCreatedAt());

        return entity;
    }

    /**
     * Converts a JPA {@link FriendshipJpaEntity} into a domain aggregate.
     *
     * @param entity the persisted JPA entity
     * @return the corresponding domain {@link Friendship}
     */
    private Friendship toDomain(FriendshipJpaEntity entity) {
        return new Friendship(
                new FriendshipId(entity.getId()),
                new PlayerId(entity.getRequesterId()),
                new PlayerId(entity.getAddresseeId()),
                FriendshipStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt()
        );
    }
}
