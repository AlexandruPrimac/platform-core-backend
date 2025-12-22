package be.kdg.platform.platformcorebackend.player.port.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;

/**
 * Port interface for create player achievement operations.
 */
public interface CreatePlayerAchievementPort {
    PlayerAchievement create(PlayerAchievement playerAchievement);
}
