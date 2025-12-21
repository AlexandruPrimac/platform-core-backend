package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for game persistence in the Game Registry.
 * <p>
 * Implements the GameRegistryPort by mapping between domain and JPA entities.
 */
@Component
@RequiredArgsConstructor
public class GameRegistryJpaAdapter implements LoadGameRegistryPort {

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

    @Override
    public Optional<Game> loadById(GameId id) {
        return repository.findById(id.id())
                .map(this::toDomain);
    }

    @Override
    public List<Game> loadByDeveloperId(DeveloperId developerId) {
        return repository.findAllByDeveloperId(developerId.id())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Game> loadAllActiveGames() {
        return repository.findAllByStatus(GameStatus.ACTIVE).stream()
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
        e.setStatus(game.getStatus());
        e.setInboundChannel(game.getInboundChannel());
        e.setOutboundChannel(game.getOutboundChannel());
        e.setExternalAcl(game.getExternalAcl());
        e.setHostUrl(game.getHostUrl());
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
                e.getStatus(),
                e.getInboundChannel(),
                e.getOutboundChannel(),
                e.getExternalAcl(),
                e.getHostUrl()
        );
    }
}