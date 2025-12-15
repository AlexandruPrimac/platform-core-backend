package be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.List;

public record BulkCreateGameAchievementsCommand(
        GameId gameId,
        List<CreateGameAchievementCommand> achievements
) { }
