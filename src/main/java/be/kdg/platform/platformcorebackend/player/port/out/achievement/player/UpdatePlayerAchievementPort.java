package be.kdg.platform.platformcorebackend.player.port.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;

/**
 * Port interface for update player achievement operations.
 */
public interface UpdatePlayerAchievementPort {
    PlayerAchievement update(PlayerAchievement playerAchievement);
}
