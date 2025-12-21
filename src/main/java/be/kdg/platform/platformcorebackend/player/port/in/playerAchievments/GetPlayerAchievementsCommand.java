package be.kdg.platform.platformcorebackend.player.port.in.playerAchievments;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
/**
 * Command for get player achievements operations.
 */

public record GetPlayerAchievementsCommand(
        AchievementCatalog achievement,
        PlayerAchievement playerAchievement
) {}
