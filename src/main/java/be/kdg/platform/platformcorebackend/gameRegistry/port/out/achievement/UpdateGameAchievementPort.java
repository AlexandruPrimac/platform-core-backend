package be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;

/**
 * Port interface for update game achievement operations.
 */
public interface UpdateGameAchievementPort {

    GameAchievement update(GameAchievement achievement);
}
