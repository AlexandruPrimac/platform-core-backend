package be.kdg.platform.platformcorebackend.player.adapter.out.friend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for friendship jpa persistence.
 */
public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, Long> {

    @Query("""
            select f from FriendshipJpaEntity f
            where (f.requesterId = :p1 and f.addresseeId = :p2)
               or (f.requesterId = :p2 and f.addresseeId = :p1)
            """)
    Optional<FriendshipJpaEntity> findBetween(UUID p1, UUID p2);


    @Query("""
            select f from FriendshipJpaEntity f
            where (f.requesterId = :pid or f.addresseeId = :pid)
            and f.status = :status
            """)
    List<FriendshipJpaEntity> findAllByPlayerAndStatus(@Param("pid") UUID pid, @Param("status") String status);


    @Query("""
            select f from FriendshipJpaEntity f
            where f.addresseeId = :pid
            and f.status = 'PENDING'
            """)
    List<FriendshipJpaEntity> findPendingByAddressee(@Param("pid") UUID pid);

    @Query("select f from FriendshipJpaEntity f where f.requesterId = :pid and f.status = 'PENDING'")
    List<FriendshipJpaEntity> findPendingByRequester(@Param("pid") UUID pid);
}

