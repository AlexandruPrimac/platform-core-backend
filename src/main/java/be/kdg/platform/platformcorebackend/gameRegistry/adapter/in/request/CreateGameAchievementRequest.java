package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.AchievementType;

public record CreateGameAchievementRequest(
        String achievementKey,
        String name,
        String description,
        AchievementType achievementType,
        Integer targetValue,
        String iconUrl,
        Integer points
) { }
