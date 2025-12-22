package be.kdg.platform.platformcorebackend.store.adapater.out.catalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.DeveloperId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for accessing the store catalog.
 * Implements {@link LoadStoreCatalogPort} to load catalog entries
 * and convert JPA entities into domain objects.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class StoreCatalogJpaAdapter implements LoadStoreCatalogPort {

    private static final String CLASS_NAME = StoreCatalogJpaAdapter.class.getSimpleName();

    /// Repositories
    private final StoreCatalogJpaRepository jpaRepository;

    /**
     * Loads a single catalog entry by its game ID.
     *
     * @param id the identifier of the game to load
     * @return optional catalog entry
     */
    @Override
    public Optional<StoreCatalogEntry> findById(GameId id) {
        log.info("[{}] Looking up catalog entry for game {}",CLASS_NAME, id);

        return jpaRepository.findById(id.id())
                .map(entity -> {
                    log.debug("[{}] Catalog entry found for game {}, converting to domain model",CLASS_NAME, id);
                    return toDomain(entity);
                });
    }
    /**
     * Only find all games that are active.
     */
    @Override
    public List<StoreCatalogEntry> findAllActive() {
        log.info("[{}] Loading ACTIVE store catalog entries", CLASS_NAME);

        List<StoreCatalogEntry> entries = jpaRepository.findByActiveTrue()
                .stream()
                .map(entity -> {
                    log.debug("Converting ACTIVE StoreCatalogJpaEntity {} to domain object",
                            entity.getGameId());
                    return toDomain(entity);
                })
                .toList();

        log.info("[{}] Loaded {} ACTIVE catalog entries", CLASS_NAME, entries.size());
        return entries;
    }

    /**
     * Converts a JPA entity into the domain {@link StoreCatalogEntry}.
     */
    private StoreCatalogEntry toDomain(StoreCatalogJpaEntity jpa) {
        return new StoreCatalogEntry(
                new GameId(jpa.getGameId()),
                new DeveloperId(jpa.getDeveloperId()),
                jpa.getName(),
                jpa.getDescription(),
                jpa.getRules(),
                jpa.getIconUrl(),
                jpa.getPrice(),
                jpa.getGenre()
        );
    }
}

