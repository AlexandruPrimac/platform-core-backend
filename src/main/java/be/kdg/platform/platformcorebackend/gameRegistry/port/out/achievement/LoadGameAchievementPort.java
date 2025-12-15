package be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadGameAchievementPort {

    Optional<GameAchievement> loadByKey(String achievementKey);

    List<GameAchievement> loadByGameId(GameId gameId);
}
