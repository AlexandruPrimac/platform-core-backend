package be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;

import java.math.BigDecimal;

/**
 * Represents a single game entry in a player's wishlist.
 *
 * <p>This is a domain-level read model containing all information required
 * to display a wished game inside the platform. It is constructed by the
 * wishlist query use case from catalog data.
 *
 * <p>Fields:
 * <ul>
 *     <li>{@link GameId} gameId — unique identifier of the wished game</li>
 *     <li>{@code name} — human-readable title of the game</li>
 *     <li>{@code description} — short summary or tagline of the game</li>
 *     <li>{@code coverImageUrl} — URL to the game's cover or thumbnail image</li>
 *     <li>{@code price} — current store price of the game (if available)</li>
 * </ul>
 *
 * <p>Note: This view is distinct from owned-game views, because wishlist
 * entries do not include ownership-specific fields such as purchase date
 * or favourite flags.
 */
public record PlayerWishlistGameView(
        GameId gameId,
        String name,
        String description,
        String coverImageUrl,
        BigDecimal price
) {
}
