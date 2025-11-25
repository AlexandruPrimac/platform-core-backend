package be.kdg.platform.platformcorebackend.player.core.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ConfigureGameMessageChannelsCommand;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ConfigureGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.GetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ResetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.ConfigureGameMessagingInfrastructurePort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.DeleteGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.LoadGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.SaveGameMessageQueueConfigurationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GameMessageQueueConfigurationUseCaseImpl
        implements ConfigureGameMessageChannelsUseCase,
        GetGameMessageChannelsUseCase,
        ResetGameMessageChannelsUseCase {

    private final LoadGameMessageQueueConfigurationPort loadPort;
    private final SaveGameMessageQueueConfigurationPort savePort;
    private final DeleteGameMessageQueueConfigurationPort deletePort;
    private final ConfigureGameMessagingInfrastructurePort messagingInfraPort;

    @Override
    public GameMessageQueueConfiguration configureChannels(ConfigureGameMessageChannelsCommand command) {
        GameId gameId = new GameId(command.gameId());

        log.debug("[GameMessageQueueConfigurationUseCaseImpl] Configure channels for gameId={}", gameId.id());

        GameMessageQueueConfiguration configuration = loadPort.findByGameId(gameId)
                .map(existing -> {
                    existing.updateChannels(command.inboundChannel(), command.outboundChannel());
                    return existing;
                })
                .orElseGet(() -> GameMessageQueueConfiguration.create(
                        gameId,
                        command.inboundChannel(),
                        command.outboundChannel()
                ));

        GameMessageQueueConfiguration savedConfiguration = savePort.save(configuration);

        // Declare the queues/topics in RabbitMQ (or other MQ) for this game
        messagingInfraPort.declareQueues(savedConfiguration);

        return savedConfiguration;
    }

    @Override
    @Transactional(readOnly = true)
    public GameMessageQueueConfiguration getByGameId(UUID gameId) {
        return loadPort.findByGameId(new GameId(gameId))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No message queue configuration found for gameId=" + gameId
                ));
    }

    @Override
    public void resetConfiguration(UUID gameId) {
        GameId gid = new GameId(gameId);

        // First delete the physical queues if a configuration exists
        Optional<GameMessageQueueConfiguration> existing = loadPort.findByGameId(gid);
        if (existing.isPresent()) {
            GameMessageQueueConfiguration configuration = existing.get();
            messagingInfraPort.deleteQueues(
                    configuration.getInboundChannel(),
                    configuration.getOutboundChannel()
            );
        }

        // Then delete the configuration from the database
        deletePort.deleteByGameId(gid);
    }
}