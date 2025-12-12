package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import lombok.Getter;

/**
 * Domain aggregate representing an achievement definition in the catalog.
 * This defines the achievement itself (not player progress).
 */
@Getter
public class AchievementCatalog {

    public static final String CLASS_NAME = AchievementCatalog.class.getName();

    private final GameId gameId;
    private final String achievementKey;
    private final String name;
    private final String description;
    private final AchievementType achievementType;
    private final Integer targetValue;  // Only for CUMULATIVE type
    private final String iconUrl;
    private final Integer points;

    private AchievementCatalog(
            GameId gameId,
            String achievementKey,
            String name,
            String description,
            AchievementType achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points
    ) {
        this.gameId = gameId;
        this.achievementKey = achievementKey;
        this.name = name;
        this.description = description;
        this.achievementType = achievementType;
        this.targetValue = targetValue;
        this.iconUrl = iconUrl;
        this.points = points;
    }

    public static AchievementCatalog create(
            GameId gameId,
            String achievementKey,
            String name,
            String description,
            AchievementType achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points
    ) {
        if (gameId == null) {
            throw new DomainException(CLASS_NAME + ": GameId cannot be null");
        }
        if (achievementKey == null || achievementKey.isBlank()) {
            throw new DomainException(CLASS_NAME + ": AchievementKey cannot be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new DomainException(CLASS_NAME + ": Name cannot be null or blank");
        }
        if (achievementType == null) {
            throw new DomainException(CLASS_NAME + ": AchievementType cannot be null");
        }
        if (achievementType == AchievementType.CUMULATIVE && (targetValue == null || targetValue <= 0)) {
            throw new DomainException(CLASS_NAME + ": CUMULATIVE achievements must have a positive target value");
        }

        return new AchievementCatalog(
                gameId,
                achievementKey,
                name,
                description,
                achievementType,
                targetValue,
                iconUrl,
                points != null ? points : 0
        );
    }

    // For JPA reconstruction
    public AchievementCatalog(
            GameId gameId,
            String achievementKey,
            String name,
            String description,
            AchievementType achievementType,
            Integer targetValue,
            String iconUrl,
            Integer points,
            boolean skipValidation
    ) {
        this.gameId = gameId;
        this.achievementKey = achievementKey;
        this.name = name;
        this.description = description;
        this.achievementType = achievementType;
        this.targetValue = targetValue;
        this.iconUrl = iconUrl;
        this.points = points;
    }
}
