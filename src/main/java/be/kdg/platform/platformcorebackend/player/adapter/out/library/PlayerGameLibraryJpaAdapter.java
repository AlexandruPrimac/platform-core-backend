package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.entities.LibraryEntry;
import be.kdg.platform.platformcorebackend.player.domain.enums.LibraryState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.library.CreatePlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Optional;

/**
 * Adapter for player game library jpa persistence.
 */
@Repository
@RequiredArgsConstructor
public class PlayerGameLibraryJpaAdapter implements LoadPlayerLibraryPort, UpdatePlayerLibraryPort, CreatePlayerLibraryPort {

    private final PlayerGameLibraryJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerGameLibrary> loadLibrary(PlayerId playerId) {
        return jpaRepository.findById(playerId.id())
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public PlayerGameLibrary updateLibrary(PlayerGameLibrary library) {
        PlayerGameLibraryJpaEntity entity = toEntity(library);
        PlayerGameLibraryJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void createLibrary(PlayerId playerId) {
        PlayerGameLibraryJpaEntity entity = new PlayerGameLibraryJpaEntity();
        entity.setPlayerId(playerId.id());

        jpaRepository.save(entity);
    }

    /**
     * Mapping: JPA → Domain
     */
    private PlayerGameLibrary toDomain(PlayerGameLibraryJpaEntity jpa) {
        PlayerGameLibrary domain = new PlayerGameLibrary(new PlayerId(jpa.getPlayerId()));

        HashMap<GameId, LibraryEntry> entries = new HashMap<>();
        jpa.getEntries().forEach(entryJpa -> {
            GameId gameId = new GameId(entryJpa.getId().getGameId());

            LibraryEntry entry;
            if (entryJpa.getState() == LibraryState.OWNED) {
                entry = LibraryEntry.newOwned(gameId, entryJpa.getPurchasedAt());
            } else {
                entry = LibraryEntry.newWishlist(gameId);
            }

            if (entryJpa.isFavourite()) {
                entry.markFavourite();
            }

            entries.put(gameId, entry);
        });

        domain.getEntries().putAll(entries);

        return domain;
    }


    /**
     * Mapping: Domain → JPA
     */
    private PlayerGameLibraryJpaEntity toEntity(PlayerGameLibrary library) {
        PlayerGameLibraryJpaEntity jpa =
                new PlayerGameLibraryJpaEntity(library.getPlayerId().id());

        jpa.getEntries().clear();

        library.getEntries().forEach((gameId, entry) -> {
            LibraryEntryJpaEntity entryJpa = new LibraryEntryJpaEntity(
                    jpa,
                    gameId.id(),
                    entry.getState(),
                    entry.isFavourite(),
                    entry.getPurchasedAt()
            );
            jpa.getEntries().add(entryJpa);
        });

        return jpa;
    }
}
