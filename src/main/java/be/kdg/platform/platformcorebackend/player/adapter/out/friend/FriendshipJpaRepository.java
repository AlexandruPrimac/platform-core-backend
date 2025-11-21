package be.kdg.platform.platformcorebackend.player.adapter.out.friend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, Long> {

    @Query("""
           select f from FriendshipJpaEntity f
           where (f.requesterId = :p1 and f.addresseeId = :p2)
              or (f.requesterId = :p2 and f.addresseeId = :p1)
           """)
    Optional<FriendshipJpaEntity> findBetween(UUID p1, UUID p2);
}
