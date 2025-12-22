package be.kdg.platform.platformcorebackend.player.port.in.game.favourite;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case interface for get favourite games use operations.
 */
public interface GetFavouriteGamesUseCase {
    PlayerGamesView getFavouriteGames(PlayerId playerId);
}
