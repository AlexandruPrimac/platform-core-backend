package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.gameStats.PlayerGameStatsResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper interface for player game stats conversions.
 */
@Mapper(componentModel = "spring")
public interface PlayerGameStatsMapper {

    @Mapping(target = "playerId", expression = "java(stats.getPlayerId().id())")
    @Mapping(target = "gameId", expression = "java(stats.getGameId().id())")
    @Mapping(target = "gamesPlayed", source = "gamesPlayed")
    @Mapping(target = "totalPlaytimeSeconds", source = "totalPlaytimeSeconds")
    @Mapping(target = "totalPlaytimeHours", expression = "java(stats.getTotalPlaytimeHours())")
    @Mapping(target = "wins", source = "wins")
    @Mapping(target = "losses", source = "losses")
    @Mapping(target = "draws", source = "draws")
    @Mapping(target = "winRate", expression = "java(stats.getWinRate())")
    @Mapping(target = "averagePlaytimeMinutes", expression = "java(stats.getAveragePlaytimeMinutes())")
    @Mapping(target = "lastPlayedAt", source = "lastPlayedAt")
    @Mapping(target = "aggregatedStats", source = "aggregatedStats")
    PlayerGameStatsResponse toResponse(PlayerGameStats stats);

    List<PlayerGameStatsResponse> toResponseList(List<PlayerGameStats> statsList);
}
