package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerInfoResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerResponse;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper interface for player conversions.
 */
@Mapper(componentModel = "spring")
public interface PlayerMapper {

    @Mapping(target = "id", expression = "java(player.getId().id())")
    @Mapping(target = "playerInfoResponse", source = "playerInfo")
    PlayerResponse toPlayerResponse(Player player);

    PlayerInfoResponse toPlayerInfoResponse(PlayerInfo playerInfo);
}
