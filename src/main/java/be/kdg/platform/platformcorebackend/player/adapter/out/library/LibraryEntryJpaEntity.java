package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import be.kdg.platform.platformcorebackend.player.domain.enums.LibraryState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LibraryEntryId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;
/**
 * JPA entity for library entry.
 */

@Entity
@Table(name = "player_game_library_entry", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class LibraryEntryJpaEntity {

    @EmbeddedId
    private LibraryEntryId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("playerId")
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerGameLibraryJpaEntity library;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false)
    private LibraryState state;

    @Column(name = "favourite", nullable = false)
    private boolean favourite;

    @Column(name = "purchased_at")
    private Instant purchasedAt;

    public LibraryEntryJpaEntity(
            PlayerGameLibraryJpaEntity library,
            UUID gameId,
            LibraryState state,
            boolean favourite,
            Instant purchasedAt
    ) {
        this.library = library;
        this.id = new LibraryEntryId(library.getPlayerId(), gameId);
        this.state = state;
        this.favourite = favourite;
        this.purchasedAt = purchasedAt;
    }
}