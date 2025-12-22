package be.kdg.platform.platformcorebackend.player.adapter.out.player;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * JPA entity for player.
 */
@Entity
@Table(name = "players", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class PlayerJpaEntity {

    private static final String CLASS_NAME = PlayerJpaEntity.class.getSimpleName();

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String discriminator;

    @Column(nullable = false)
    private String email;

    @Column
    private String avatarUrl;

    @Column
    private String bio;

    // ---- Timestamps ----
    @Column(nullable = false)
    private java.time.LocalDateTime createdAt;

    @Column
    private java.time.LocalDateTime updatedAt;
}
