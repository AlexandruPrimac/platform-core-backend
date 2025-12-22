package be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;

import java.util.List;

/**
 * Use case interface for create game achievement use operations.
 */
public interface CreateGameAchievementUseCase {

    GameAchievement createOne(CreateGameAchievementCommand command);

    List<GameAchievement> createMany(BulkCreateGameAchievementsCommand command);
}
