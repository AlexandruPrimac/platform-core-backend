package be.kdg.platform.platformcorebackend.player.core.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels.ConfigureGameMessageChannelsCommand;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels.ConfigureGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.GetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ResetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.ConfigureGameMessagingInfrastructurePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case implementation for setting up game message queue infrastructure.
 * Note: Channel configuration is now a projection from another BC (stored in game_catalog).
 * This use case only manages the RabbitMQ infrastructure setup based on that projection.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GameMessageQueueConfigurationUseCaseImpl
        implements ConfigureGameMessageChannelsUseCase,
        GetGameMessageChannelsUseCase,
        ResetGameMessageChannelsUseCase {

    private static final String CLASS_NAME = GameMessageQueueConfigurationUseCaseImpl.class.getSimpleName();

    private final LoadGameCatalogPort loadGameCatalogPort;
    private final ConfigureGameMessagingInfrastructurePort messagingInfraPort;

    /**
     * Setup RabbitMQ infrastructure based on game catalog projection.
     * This reads channel configuration from the game catalog and declares the queues.
     */
    @Override
    public GameCatalogEntry configureChannels(ConfigureGameMessageChannelsCommand command) {
        GameId gameId = new GameId(command.gameId());

        log.debug("[{}] Setup infrastructure for gameId={}", CLASS_NAME, gameId.id());

        GameCatalogEntry catalog = loadGameCatalogPort.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No game catalog entry found for gameId=" + gameId.id()
                ));

        // Declare the queues/topics in RabbitMQ based on catalog projection
        messagingInfraPort.declareQueues(
                gameId.id(),
                catalog.inboundChannel(),
                catalog.outboundChannel()
        );

        log.info("[{}] Declared queues for game {}: in='{}', out='{}'",
                CLASS_NAME, gameId.id(), catalog.inboundChannel(), catalog.outboundChannel());

        return catalog;
    }

    @Override
    @Transactional(readOnly = true)
    public GameCatalogEntry getByGameId(UUID gameId) {
        return loadGameCatalogPort.findById(new GameId(gameId))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No game catalog entry found for gameId=" + gameId
                ));
    }

    @Override
    public void resetConfiguration(UUID gameId) {
        GameId gid = new GameId(gameId);

        log.debug("[{}] Reset infrastructure for gameId={}", CLASS_NAME, gid.id());

        // Load catalog to get channel names
        GameCatalogEntry catalog = loadGameCatalogPort.findById(gid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No game catalog entry found for gameId=" + gameId
                ));

        // Delete the physical queues
        messagingInfraPort.deleteQueues(
                catalog.inboundChannel(),
                catalog.outboundChannel()
        );

        log.info("[{}] Deleted queues for game {}", CLASS_NAME, gid.id());
    }
}