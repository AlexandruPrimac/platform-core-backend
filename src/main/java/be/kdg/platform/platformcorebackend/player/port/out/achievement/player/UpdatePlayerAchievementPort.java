package be.kdg.platform.platformcorebackend.player.port.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;

public interface UpdatePlayerAchievementPort {
    PlayerAchievement update(PlayerAchievement playerAchievement);
}
