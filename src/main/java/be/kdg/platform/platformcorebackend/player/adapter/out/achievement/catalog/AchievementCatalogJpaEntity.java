package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.AchievementCatalogId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;
/**
 * JPA entity for achievement catalog.
 */

@Entity
@Table(name = "achievement_catalog", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class AchievementCatalogJpaEntity {

    private static final String CLASS_NAME = AchievementCatalogJpaEntity.class.getSimpleName();

    @EmbeddedId
    private AchievementCatalogId id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "achievement_type", nullable = false, length = 20)
    private AchievementType achievementType;

    @Column(name = "target_value")
    private Integer targetValue;

    @Column(name = "icon_url", length = 500)
    private String iconUrl;

    @Column(name = "points", nullable = false)
    private Integer points = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public AchievementCatalogJpaEntity(
            UUID gameId,
            String achievementKey,
            String name,
            String description,
            AchievementType achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points
    ) {
        this.id = new AchievementCatalogId(gameId, achievementKey);
        this.name = name;
        this.description = description;
        this.achievementType = achievementType;
        this.targetValue = targetValue;
        this.iconUrl = iconUrl;
        this.points = points != null ? points : 0;
    }
}
