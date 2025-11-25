package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.CreateGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse.CreateGameSessionResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.CreateGameSessionResponse.PlayerInfoResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface GameSessionMapper {

    // Request → Command (UUID parsing only)
    @Mapping(target = "gameId", expression = "java(UUID.fromString(req.gameId()))")
    @Mapping(target = "player1Id", expression = "java(UUID.fromString(req.player1Id()))")
    @Mapping(
            target = "player2Id",
            expression = "java(req.player2Id() != null ? UUID.fromString(req.player2Id()) : null)"
    )
    @Mapping(target = "mode", source = "req.mode")
    CreateGameSessionCommand toCommand(CreateGameSessionRequest req);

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
