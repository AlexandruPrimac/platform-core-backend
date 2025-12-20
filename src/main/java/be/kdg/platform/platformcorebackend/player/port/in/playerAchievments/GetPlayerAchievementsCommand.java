package be.kdg.platform.platformcorebackend.player.port.in.playerAchievments;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;

public record GetPlayerAchievementsCommand(
        AchievementCatalog achievement,
        PlayerAchievement playerAchievement
) {}
