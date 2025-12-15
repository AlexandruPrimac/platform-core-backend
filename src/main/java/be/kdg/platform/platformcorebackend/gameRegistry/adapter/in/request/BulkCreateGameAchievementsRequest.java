package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import java.util.List;

public record BulkCreateGameAchievementsRequest(
        List<CreateGameAchievementRequest> achievements
) { }
