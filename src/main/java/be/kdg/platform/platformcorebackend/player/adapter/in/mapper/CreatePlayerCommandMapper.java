package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.CreatePlayerRequest;
import be.kdg.platform.platformcorebackend.player.port.in.player.CreatePlayerCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

/**
 * Mapper interface for create player command conversions.
 */
@Mapper(componentModel = "spring", imports = {UUID.class})
public interface CreatePlayerCommandMapper {

    @Mapping(target = "playerId", expression = "java(UUID.fromString(keycloakUserId))")
    @Mapping(target = "displayName", source = "request.name")
    @Mapping(target = "email", source = "request.email")
    @Mapping(target = "profilePictureUrl", source = "request.avatarUrl")
    @Mapping(target = "bio", source = "request.bio")
    CreatePlayerCommand toCommand(String keycloakUserId, CreatePlayerRequest request);
}
