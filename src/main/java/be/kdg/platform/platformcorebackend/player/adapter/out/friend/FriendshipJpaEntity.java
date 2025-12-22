package be.kdg.platform.platformcorebackend.player.adapter.out.friend;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity for friendship.
 */
@Entity
@Table(name = "friendships", schema = "platform_core_player")
@Getter
@Setter
public class FriendshipJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private UUID requesterId;

    @Column(nullable = false)
    private UUID addresseeId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public FriendshipJpaEntity() {
    }
}
