package be.kdg.platform.platformcorebackend.player.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.ConfigureGameMessageChannelsRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.GameMessageQueueConfigurationResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ConfigureGameMessageChannelsCommand;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface GameMessageQueueConfigurationMapper {

    // This one is simple enough that we just do it manually as a default method
    default ConfigureGameMessageChannelsCommand toCommand(
            UUID gameId,
            ConfigureGameMessageChannelsRequest request
    ) {
        return new ConfigureGameMessageChannelsCommand(
                gameId,
                request.inboundChannel(),
                request.outboundChannel()
        );
    }

    default UUID map(GameId value) {
        return value.id();
    }

    // Map GameCatalogEntry to response (only extract queue config fields)
    default GameMessageQueueConfigurationResponse toResponse(GameCatalogEntry catalog) {
        return new GameMessageQueueConfigurationResponse(
                catalog.id().id(),
                catalog.inboundChannel(),
                catalog.outboundChannel()
        );
    }
}