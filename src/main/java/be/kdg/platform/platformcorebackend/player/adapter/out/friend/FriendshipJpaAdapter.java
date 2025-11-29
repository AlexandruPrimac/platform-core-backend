package be.kdg.platform.platformcorebackend.player.adapter.out.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.FriendshipId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.LoadFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.UpdateFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FriendshipJpaAdapter implements LoadFriendshipPort, UpdateFriendshipPort {

    private final FriendshipJpaRepository repository;

    public FriendshipJpaAdapter(FriendshipJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Friendship> findFriendshipBetween(PlayerId player1, PlayerId player2) {
        return repository.findBetween(player1.id(), player2.id())
                .map(this::toDomain);
    }

    @Override
    public List<Friendship> findByPlayerAndStatus(PlayerId playerId, FriendshipStatus status) {
        return repository.findAllByPlayerAndStatus(playerId.id(), status.name())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Friendship> findPendingRequestsFor(PlayerId addresseeId) {
        return repository.findPendingByAddressee(addresseeId.id())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Friendship save(Friendship friendship) {
        FriendshipJpaEntity entity = toEntity(friendship);
        if (entity.getCreatedAt() == null) entity.setCreatedAt(LocalDateTime.now());
        return toDomain(repository.save(entity));
    }
    @Override
    public List<Friendship> findPendingRequestsFrom(PlayerId requesterId) {
        return repository.findPendingByRequester(requesterId.id())
                .stream().map(this::toDomain).toList();
    }


    @Override
    @Transactional
    public void delete(Friendship friendship) {
        if (friendship.getId() != null) {
            repository.deleteById(friendship.getId().id());
        }
    }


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
