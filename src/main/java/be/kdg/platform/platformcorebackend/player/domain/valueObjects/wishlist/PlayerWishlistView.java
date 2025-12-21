package be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.List;

/**
 * Represents the complete wishlist of a player in the domain layer.
 *
 * <p>This view is returned by the wishlist query use case and contains:
 * <ul>
 *     <li>The {@link PlayerId} of the player</li>
 *     <li>A list of {@link PlayerWishlistGameView} objects describing each wished game</li>
 * </ul>
 *
 * <p>This record is a pure read-model used to transfer wishlist data out of the domain.
 */
public record PlayerWishlistView(
        PlayerId playerId,
        List<PlayerWishlistGameView> games
) {
}
