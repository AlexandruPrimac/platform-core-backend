package be.kdg.platform.platformcorebackend.store.adapater.out.catalog;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.DeveloperId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StoreCatalogJpaAdapter implements LoadStoreCatalogPort {

    private final StoreCatalogJpaRepository jpaRepository;

    @Override
    public List<StoreCatalogEntry> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<StoreCatalogEntry> findById(GameId id) {
        return jpaRepository.findById(id.id())
                .map(this::toDomain);
    }

    @Override
    public List<StoreCatalogEntry> findByNameContainingIgnoreCase(String partialName) {
        return jpaRepository.findByNameContainingIgnoreCase(partialName)
                .stream()
                .map(this::toDomain)
                .toList();
    }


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
