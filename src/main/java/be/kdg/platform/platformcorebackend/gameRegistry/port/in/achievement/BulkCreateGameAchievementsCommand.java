package be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.List;

/**
 * Command for bulk create game achievements operations.
 */
public record BulkCreateGameAchievementsCommand(
        GameId gameId,
        List<CreateGameAchievementCommand> achievements
) {
}
