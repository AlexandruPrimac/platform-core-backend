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
 * Domain class for player achievement id.
 */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PlayerAchievementId implements Serializable {

    @Column(name = "player_id", nullable = false, updatable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "achievement_key", nullable = false, updatable = false, length = 100)
    private String achievementKey;
}
