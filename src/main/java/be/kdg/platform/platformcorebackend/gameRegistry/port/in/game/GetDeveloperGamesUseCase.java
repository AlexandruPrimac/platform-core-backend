package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import java.util.List;
import java.util.UUID;

/**
 * Input port (Use Case) for retrieving games belonging to a specific developer.
 */
public interface GetDeveloperGamesUseCase {
    /**
     * Retrieves all games registered by a specific developer.
     *
     * @param developerId the raw UUID of the developer
     * @return a list of {@link Game} objects owned by the developer
     */
    List<Game> getGamesByDeveloper(UUID developerId);
}