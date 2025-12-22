package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.AchievementType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * JPA entity for game achievement.
 */
@Entity
@Table(name = "game_achievements", schema = "platform_core_game_registry")
@Getter
@Setter
@NoArgsConstructor
public class GameAchievementJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false, unique = true)
    private String achievementKey;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AchievementType achievementType;

    private Integer targetValue;

    private String iconUrl;

    @Column(nullable = false)
    private Integer points;
}
