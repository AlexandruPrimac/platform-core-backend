package be.kdg.platform.platformcorebackend.player.adapter.out.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter for game catalog jpa persistence.
 */
@Repository
@RequiredArgsConstructor
public class GameCatalogJpaAdapter implements LoadGameCatalogPort {

    private final GameCatalogJpaRepository jpaRepository;

    @Override
    @Cacheable(value = "gameCatalog", key = "#id.id()")
    public Optional<GameCatalogEntry> findById(GameId id) {
        return jpaRepository.findById(id.id())
                .map(this::toDomain);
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
