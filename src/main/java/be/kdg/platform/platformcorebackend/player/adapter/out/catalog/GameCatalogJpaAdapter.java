package be.kdg.platform.platformcorebackend.player.adapter.out.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class GameCatalogJpaAdapter implements LoadGameCatalogPort {

    public static final String CLASS_NAME = GameCatalogJpaAdapter.class.getName();

    private final GameCatalogJpaRepository jpaRepository;

    @Override
    @Cacheable(value = "gameCatalog", key = "'all'")
    public List<GameCatalogEntry> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Cacheable(value = "gameCatalog", key = "#id.id()")
    public Optional<GameCatalogEntry> findById(GameId id) {
        return jpaRepository.findById(id.id())
                .map(this::toDomain);
    }

    @Override
    @Cacheable(value = "gameCatalogSearch", key = "#partialName")
    public List<GameCatalogEntry> findByNameContainingIgnoreCase(String partialName) {
        return jpaRepository.findByNameContainingIgnoreCase(partialName)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Cacheable(value = "gameCatalogHostUrl", key = "#id.id()")
    public String findHostUrlById(GameId id) {
        return jpaRepository.findById(id.id())
                .map(GameCatalogJpaEntity::getHostUrl)
                .orElseThrow(() -> new IllegalStateException(
                        "Host URL not found for GameId: " + id.id()
                ));
    }


    private GameCatalogEntry toDomain(GameCatalogJpaEntity jpa) {
        return new GameCatalogEntry(
                new GameId(jpa.getGameId()),
                jpa.getName(),
                jpa.getDescription(),
                jpa.getIconUrl(),
                jpa.getHostUrl(),
                jpa.getPrice(),
                jpa.getGenre(),
                jpa.getInboundChannel(),
                jpa.getOutboundChannel(),
                jpa.getExternalAcl() != null ? jpa.getExternalAcl() : false
        );
    }
}
