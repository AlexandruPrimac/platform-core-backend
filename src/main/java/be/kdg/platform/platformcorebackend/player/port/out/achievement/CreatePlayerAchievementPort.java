package be.kdg.platform.platformcorebackend.player.port.out.achievement;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;

public interface CreatePlayerAchievementPort {
    PlayerAchievement create(PlayerAchievement playerAchievement);
}
