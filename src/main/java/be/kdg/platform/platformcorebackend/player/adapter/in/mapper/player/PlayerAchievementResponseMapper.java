package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.achievements.PlayerAchievementResponse;
import be.kdg.platform.platformcorebackend.player.port.in.playerAchievments.GetPlayerAchievementsCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper interface for player achievement response conversions.
 */
@Mapper(componentModel = "spring")
public interface PlayerAchievementResponseMapper {

    @Mapping(source = "achievement.achievementKey", target = "achievementKey")
    @Mapping(source = "achievement.name", target = "name")
    @Mapping(source = "achievement.description", target = "description")
    @Mapping(source = "achievement.iconUrl", target = "iconUrl")
    @Mapping(source = "achievement.points", target = "points")
    @Mapping(source = "achievement.targetValue", target = "targetValue")

    @Mapping(
            target = "unlocked",
            expression = "java(result.playerAchievement() != null && result.playerAchievement().isUnlocked())"
    )
    @Mapping(
            target = "currentProgress",
            expression = "java(result.playerAchievement() != null ? result.playerAchievement().getCurrentProgress() : null)"
    )
    @Mapping(
            target = "completedAt",
            expression = "java(result.playerAchievement() != null ? result.playerAchievement().getCompletedAt() : null)"
    )
    PlayerAchievementResponse toResponse(GetPlayerAchievementsCommand result);
}
