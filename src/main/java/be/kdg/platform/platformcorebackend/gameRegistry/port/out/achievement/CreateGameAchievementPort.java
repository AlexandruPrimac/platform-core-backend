package be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;

public interface CreateGameAchievementPort {

    GameAchievement create(GameAchievement achievement);
}
