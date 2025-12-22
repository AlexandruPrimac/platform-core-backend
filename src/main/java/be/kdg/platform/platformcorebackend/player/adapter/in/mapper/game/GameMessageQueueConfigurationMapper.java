package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.message.ConfigureGameMessageChannelsRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.messageQueueConfig.GameMessageQueueConfigurationResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels.ConfigureGameMessageChannelsCommand;
import org.mapstruct.Mapper;

import java.util.UUID;

/**
 * Mapper interface for game message queue configuration conversions.
 */
@Mapper(componentModel = "spring")
public interface GameMessageQueueConfigurationMapper {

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

    default GameMessageQueueConfigurationResponse toResponse(GameCatalogEntry catalog) {
        return new GameMessageQueueConfigurationResponse(
                catalog.id().id(),
                catalog.inboundChannel(),
                catalog.outboundChannel()
        );
    }
}