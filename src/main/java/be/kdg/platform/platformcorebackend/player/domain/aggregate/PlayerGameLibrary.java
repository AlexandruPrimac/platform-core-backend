package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.entities.LibraryEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Domain class for player game library.
 */
@Getter
public final class PlayerGameLibrary {

    private final PlayerId playerId;
    private final Map<GameId, LibraryEntry> entries = new HashMap<>();

    public PlayerGameLibrary(PlayerId playerId) {
        this.playerId = playerId;
    }

    public void addOwnedGame(GameId gameId, Instant purchasedAt) {
        LibraryEntry entry = entries.get(gameId);

        if (entry == null) {
            entries.put(gameId, LibraryEntry.newOwned(gameId, purchasedAt));
            return;
        }

        if (entry.isOwned()) {
            return;
        }

        entry.upgradeToOwned(purchasedAt);
    }

    public void addToWishlist(GameId gameId) {
        LibraryEntry entry = entries.get(gameId);
        if (entry == null) {
            entries.put(gameId, LibraryEntry.newWishlist(gameId));
            return;
        }
    }

    public void removeFromWishlist(GameId gameId) {
        LibraryEntry entry = entries.get(gameId);
        if (entry != null && !entry.isOwned()) {
            entries.remove(gameId);
        }
    }

    public List<GameId> getWishlist() {
        return entries.values().stream()
                .filter(entry -> !entry.isOwned())
                .map(LibraryEntry::getGameId)
                .collect(Collectors.toList());
    }

    public void markFavourite(GameId gameId) {
        LibraryEntry entry = requireEntry(gameId);
        entry.markFavourite();
    }

    public void unmarkFavourite(GameId gameId) {
        LibraryEntry entry = requireEntry(gameId);
        entry.unmarkFavourite();
    }

    public List<GameId> getFavourites() {
        return entries.values().stream()
                .filter(LibraryEntry::isOwned)
                .filter(LibraryEntry::isFavourite)
                .map(LibraryEntry::getGameId)
                .collect(Collectors.toList());
    }

    private LibraryEntry requireEntry(GameId gameId) {
        LibraryEntry entry = entries.get(gameId);
        if (entry == null) {
            throw new DomainException("Game not in library: " + gameId.id());
        }
        return entry;
    }
}

