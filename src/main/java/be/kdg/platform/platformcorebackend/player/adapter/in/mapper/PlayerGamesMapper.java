package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGameViewResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGamesViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper interface for player games conversions.
 */
@Mapper(componentModel = "spring")
public interface PlayerGamesMapper {

    @Mapping(target = "gameId", expression = "java(view.gameId().id())")
    PlayerGameViewResponse toResponse(PlayerGameView view);

    @Mapping(target = "games", source = "games")
    PlayerGamesViewResponse toResponse(PlayerGamesView view);
}
