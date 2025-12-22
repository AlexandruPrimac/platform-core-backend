package be.kdg.platform.platformcorebackend.gameRegistry.port.out.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.List;
import java.util.Optional;

/**
 * Port for game persistence operations in the Game Registry.
 * <p>
 * Defines the contract for loading and saving games.
 */
public interface LoadGameRegistryPort {
    Game save(Game game);
    List<Game> loadAll();

    Optional<Game> loadById(GameId id);
    List<Game> loadByDeveloperId(DeveloperId developerId);
    List<Game> loadAllActiveGames();
}