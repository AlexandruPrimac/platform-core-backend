package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerAchievementId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;
/**
 * JPA entity for player achievement.
 */

@Entity
@Table(name = "player_achievements", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class PlayerAchievementJpaEntity {

    private static final String CLASS_NAME = PlayerAchievementJpaEntity.class.getSimpleName();

    @EmbeddedId
    private PlayerAchievementId id;

    @Column(name = "current_progress")
    private Integer currentProgress;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "unlocked", nullable = false)
    private boolean unlocked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public PlayerAchievementJpaEntity(
            UUID playerId,
            UUID gameId,
            String achievementKey,
            Integer currentProgress,
            Instant completedAt,
            boolean unlocked
    ) {
        this.id = new PlayerAchievementId(playerId, gameId, achievementKey);
        this.currentProgress = currentProgress;
        this.completedAt = completedAt;
        this.unlocked = unlocked;
    }
}
