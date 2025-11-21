package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.entities.LibraryEntry;
import be.kdg.platform.platformcorebackend.player.domain.enums.LibraryState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PlayerGameLibraryJpaAdapter implements PlayerGameLibraryRepository {

    private final PlayerGameLibraryJpaRepository jpaRepository;

    @Override
    public Optional<PlayerGameLibrary> findByPlayerId(PlayerId playerId) {
        return jpaRepository.findById(playerId.id())
                .map(this::toDomain);
    }

    @Override
    public PlayerGameLibrary save(PlayerGameLibrary library) {
        PlayerGameLibraryJpaEntity entity = toEntity(library);
        PlayerGameLibraryJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }


    /**
     *  Mapping: JPA → Domain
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
     *  Mapping: Domain → JPA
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
