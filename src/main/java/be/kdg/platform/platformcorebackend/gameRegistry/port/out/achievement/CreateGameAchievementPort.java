package be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;

/**
 * Port interface for create game achievement operations.
 */
public interface CreateGameAchievementPort {

    GameAchievement create(GameAchievement achievement);
}
