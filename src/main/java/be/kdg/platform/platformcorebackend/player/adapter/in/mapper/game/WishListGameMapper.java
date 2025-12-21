package be.kdg.platform.platformcorebackend.player.adapter.in.mapper.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.wishlist.PlayerWishlistViewResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.wishlist.WishListGameResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.wishlist.PlayerWishlistView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps domain wishlist view objects to API response DTOs.
 *
 * <p>This mapper converts:
 * <ul>
 *     <li>{@link PlayerWishlistGameView} → {@link WishListGameResponse}</li>
 *     <li>{@link PlayerWishlistView} → {@link PlayerWishlistViewResponse}</li>
 * </ul>
 *
 * <p>Used by the PlayerWishlistController to expose wishlist data through the API.
 */
@Mapper(componentModel = "spring")
public interface WishListGameMapper {

    @Mapping(target = "gameId", expression = "java(view.gameId().id())")
    WishListGameResponse toResponse(PlayerWishlistGameView view);

    @Mapping(target = "playerId", expression = "java(view.playerId().id())")
    @Mapping(target = "games", source = "games")
    PlayerWishlistViewResponse toResponse(PlayerWishlistView view);
}
