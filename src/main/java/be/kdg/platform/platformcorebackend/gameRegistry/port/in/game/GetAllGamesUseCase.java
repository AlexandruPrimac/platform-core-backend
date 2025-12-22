package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;

import java.util.List;

/**
 * Use Case interface for retrieving all games.
 */
public interface GetAllGamesUseCase {
    List<Game> getAllGames();
}