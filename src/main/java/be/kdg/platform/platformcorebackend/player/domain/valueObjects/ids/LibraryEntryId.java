package be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/**
 * Domain class for library entry id.
 */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class LibraryEntryId implements Serializable {

    @Column(name = "player_id", nullable = false, updatable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;
}
