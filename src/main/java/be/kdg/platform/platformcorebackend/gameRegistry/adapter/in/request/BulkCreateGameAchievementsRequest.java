package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import java.util.List;

/**
 * Request DTO for bulk creating game achievements.
 */
public record BulkCreateGameAchievementsRequest(
        List<CreateGameAchievementRequest> achievements
) { }
