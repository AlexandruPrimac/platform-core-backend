package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.mapper;

import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.ConfigureGameMessageChannelsRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.response.GameMessageQueueConfigurationResponse;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.ConfigureGameMessageChannelsCommand;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GameMessageQueueConfigurationMapper {

    public ConfigureGameMessageChannelsCommand toCommand(
            UUID gameId,
            ConfigureGameMessageChannelsRequest request
    ) {
        return new ConfigureGameMessageChannelsCommand(
                gameId,
                request.inboundChannel(),
                request.outboundChannel()
        );
    }

    public GameMessageQueueConfigurationResponse toResponse(GameMessageQueueConfiguration configuration) {
        return new GameMessageQueueConfigurationResponse(
                configuration.getGameId().id(),
                configuration.getInboundChannel(),
                configuration.getOutboundChannel()
        );
    }
}