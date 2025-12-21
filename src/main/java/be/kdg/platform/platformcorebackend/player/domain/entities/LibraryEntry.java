package be.kdg.platform.platformcorebackend.player.domain.entities;


import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.LibraryState;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import lombok.Getter;

import java.time.Instant;

/**
 * Domain class for library entry.
 */
@Getter
public final class LibraryEntry {

    private static final String CLASS_NAME = LibraryEntry.class.getSimpleName();

    private final GameId gameId;
    private LibraryState state;
    private boolean favourite;
    private Instant purchasedAt;

    private LibraryEntry(GameId gameId, LibraryState state, boolean favourite, Instant purchasedAt) {
        this.gameId = gameId;
        this.state = state;
        this.favourite = favourite;
        this.purchasedAt = purchasedAt;
    }

    public static LibraryEntry newOwned(GameId gameId, Instant purchasedAt) {
        return new LibraryEntry(gameId, LibraryState.OWNED, false, purchasedAt);
    }

    public static LibraryEntry newWishlist(GameId gameId) {
        return new LibraryEntry(gameId, LibraryState.WISHLIST, false, null);
    }

    public boolean isOwned() {
        return state == LibraryState.OWNED;
    }

    public void upgradeToOwned(Instant purchasedAt) {
        this.state = LibraryState.OWNED;
        this.purchasedAt = purchasedAt;
    }

    public void markFavourite() {
        if (!isOwned()) {
            throw new DomainException("Only owned games can be added to favourite");
        }
        this.favourite = true;
    }

    public void unmarkFavourite() {
        this.favourite = false;
    }
}

