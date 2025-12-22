package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.achievement;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.util.List;

/**
 * Represents the parsed and validated achievement payload from a game event.
 *
 * @param gameId       The game for which achievements are being reported
 * @param achievements List of validated achievements (invalid achievements are filtered out during parsing)
 */
public record AchievementPayload(
        GameId gameId,
        List<AchievementData> achievements
) {
}
