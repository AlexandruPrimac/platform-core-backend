package be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

/**
 * Command for create game achievement operations.
 */
public record CreateGameAchievementCommand(
        GameId gameId,
        String achievementKey,
        String name,
        String description,
        AchievementType achievementType,
        Integer targetValue,
        String iconUrl,
        Integer points
) {
}

