package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.CreatePlayerRequest;
import be.kdg.platform.platformcorebackend.player.port.in.player.CreatePlayerCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CreatePlayerCommandMapper {

    @Mapping(target = "displayName", source = "name")
    @Mapping(target = "profilePictureUrl", source = "avatarUrl")
    CreatePlayerCommand toCommand(CreatePlayerRequest request);

}