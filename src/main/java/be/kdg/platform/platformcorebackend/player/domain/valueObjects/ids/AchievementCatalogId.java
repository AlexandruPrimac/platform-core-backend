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
 * Composite identifier for an Achievement Catalog entry.
 * <p>
 * This embeddable value object uniquely identifies an achievement within
 * the context of a specific game. It consists of:
 * <ul>
 *     <li>{@code gameId} – the unique identifier of the game</li>
 *     <li>{@code achievementKey} – a unique key identifying the achievement within the game</li>
 * </ul>
 * <p>
 * This class is immutable from a persistence perspective and is intended
 * to be used as an embedded ID in JPA entities.
 */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class AchievementCatalogId implements Serializable {

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "achievement_key", nullable = false, updatable = false, length = 100)
    private String achievementKey;
}
