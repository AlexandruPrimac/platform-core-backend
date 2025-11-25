package be.kdg.platform.platformcorebackend.player.adapter.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.DeleteGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.LoadGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.SaveGameMessageQueueConfigurationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GameMessageQueueConfigurationJpaAdapter
        implements LoadGameMessageQueueConfigurationPort,
        SaveGameMessageQueueConfigurationPort,
        DeleteGameMessageQueueConfigurationPort {

    private final GameMessageQueueConfigurationJpaRepository repository;

    @Override
    public Optional<GameMessageQueueConfiguration> findByGameId(GameId gameId) {
        return repository.findByGameId(gameId.id())
                .map(this::toDomain);
    }

    @Override
    public GameMessageQueueConfiguration save(GameMessageQueueConfiguration configuration) {
        GameMessageQueueConfigurationJpaEntity entity =
                repository.findByGameId(configuration.getGameId().id())
                        .orElseGet(GameMessageQueueConfigurationJpaEntity::new);

        entity.setGameId(configuration.getGameId().id());
        entity.setInboundChannel(configuration.getInboundChannel());
        entity.setOutboundChannel(configuration.getOutboundChannel());

        GameMessageQueueConfigurationJpaEntity saved = repository.save(entity);

        return toDomain(saved);
    }

    private GameMessageQueueConfiguration toDomain(GameMessageQueueConfigurationJpaEntity entity) {
        return GameMessageQueueConfiguration.create(
                new GameId(entity.getGameId()),
                entity.getInboundChannel(),
                entity.getOutboundChannel()
        );
    }


    @Override
    public void deleteByGameId(GameId gameId) {
        repository.deleteByGameId(gameId.id());
    }
}