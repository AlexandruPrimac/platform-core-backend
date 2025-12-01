package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GameRegistryJpaAdapter implements GameRegistryPort {

    private final GameJpaRepository repository;

    @Override
    public Game save(Game game) {
        GameJpaEntity entity = toEntity(game);
        GameJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Game> loadAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private GameJpaEntity toEntity(Game game) {
        GameJpaEntity e = new GameJpaEntity();
        e.setId(game.getId().id());
        e.setDeveloperId(game.getDeveloperId().id());
        e.setName(game.getName());
        e.setDescription(game.getDescription());
        e.setRules(game.getRules());
        e.setGenre(game.getGenre());
        e.setIconUrl(game.getIconUrl());
        e.setPrice(game.getPrice());
        e.setInboundChannel(game.getInboundChannel());
        e.setOutboundChannel(game.getOutboundChannel());
        return e;
    }

    private Game toDomain(GameJpaEntity e) {
        return new Game(
                new GameId(e.getId()),
                new DeveloperId(e.getDeveloperId()),
                e.getName(),
                e.getDescription(),
                e.getRules(),
                e.getGenre(),
                e.getIconUrl(),
                e.getPrice(),
                e.getInboundChannel(),
                e.getOutboundChannel()
        );
    }
}