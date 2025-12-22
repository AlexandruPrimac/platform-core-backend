package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
/**
 * JPA entity for player game library.
 */

@Entity
@Table(name = "player_game_library", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class PlayerGameLibraryJpaEntity {

    @Id
    @Column(name = "player_id", nullable = false, updatable = false)
    private UUID playerId;

    @OneToMany(
            mappedBy = "library",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<LibraryEntryJpaEntity> entries = new HashSet<>();

    public PlayerGameLibraryJpaEntity(UUID playerId) {
        this.playerId = playerId;
    }
}