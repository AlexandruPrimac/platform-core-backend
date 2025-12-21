package be.kdg.platform.platformcorebackend.player.port.in.game;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case interface for get favourite games use operations.
 */
public interface GetFavouriteGamesUseCase {
    PlayerGamesView getFavouriteGames(PlayerId playerId);
}
