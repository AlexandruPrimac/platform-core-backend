package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.lobby;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.lobby.LobbyResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper interface for lobby conversions.
 */
@Mapper(componentModel = "spring")
public interface LobbyMapper {

    @Mapping(target = "id", expression = "java(lobby.getId().id())")
    @Mapping(target = "gameId", expression = "java(lobby.getGameId().id())")
    @Mapping(target = "ownerPlayerId", expression = "java(lobby.getOwnerPlayerId().id())")
    @Mapping(
            target = "opponentPlayerId",
            expression = "java(lobby.getOpponentPlayerId() != null ? lobby.getOpponentPlayerId().id() : null)"
    )
    LobbyResponse toResponse(Lobby lobby);
}
