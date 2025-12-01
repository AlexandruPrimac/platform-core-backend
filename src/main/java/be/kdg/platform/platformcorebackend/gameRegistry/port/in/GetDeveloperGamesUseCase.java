package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import java.util.List;
import java.util.UUID;

/**
 * Use Case for developers to see their own registered games.
 */
public interface GetDeveloperGamesUseCase {
    List<Game> getGamesByDeveloper(UUID developerId);
}