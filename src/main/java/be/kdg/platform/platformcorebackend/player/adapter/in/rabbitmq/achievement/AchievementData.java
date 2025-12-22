package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.achievement;

import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Optional;

/**
 * Represents a parsed and validated achievement from the game event payload.
 *
 * @param achievementKey  The unique identifier for the achievement
 * @param achievementName The display name of the achievement
 * @param playerId        The player who earned this achievement
 * @param type            The achievement type (BINARY or CUMULATIVE)
 * @param progress        Progress value for CUMULATIVE achievements (empty for BINARY)
 * @param completed       Completion flag for BINARY achievements (empty for CUMULATIVE)
 */
public record AchievementData(
        String achievementKey,
        String achievementName,
        PlayerId playerId,
        AchievementType type,
        Optional<Integer> progress,
        Optional<Boolean> completed
) {
}
