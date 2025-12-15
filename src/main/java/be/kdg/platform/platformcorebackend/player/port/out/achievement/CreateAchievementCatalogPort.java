package be.kdg.platform.platformcorebackend.player.port.out.achievement;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.AchievementCatalog;

public interface CreateAchievementCatalogPort {
    AchievementCatalog create(AchievementCatalog achievementCatalog);
}
