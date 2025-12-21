package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse.CreateGameSessionResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse.PlayerInfoResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper interface for game session conversions.
 */
@Mapper(componentModel = "spring")
public interface GameSessionMapper {

    // Domain Aggregate → API Response
    @Mapping(target = "sessionId", expression = "java(gameSession.getGameMatchId().id())")
    @Mapping(target = "gameId", expression = "java(gameSession.getGameId().id())")
    @Mapping(target = "mode", source = "gameSession.gameSessionMode")
    @Mapping(target = "callbackUrl", source = "gameSession.callbackUrl")
    @Mapping(target = "players", expression = "java(toPlayerInfoList(gameSession.getPlayers()))")
    @Mapping(target = "launchUrl", source = "launchUrl")
    CreateGameSessionResponse toResponse(GameSession gameSession, String launchUrl);


    // Player list mapper
    default java.util.List<PlayerInfoResponse> toPlayerInfoList(java.util.List<GameSessionPlayer> players) {
        return players.stream()
                .map(p -> new PlayerInfoResponse(
                        p.playerId().id(),
                        p.type(),
                        p.side(),
                        p.toString()
                ))
                .toList();
    }
}
