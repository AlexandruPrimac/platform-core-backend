package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.DeleteGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.LoadGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.SaveGameMessageQueueConfigurationPort;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.ids.GameId;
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