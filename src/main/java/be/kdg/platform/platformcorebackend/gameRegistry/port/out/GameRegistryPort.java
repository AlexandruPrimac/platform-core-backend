package be.kdg.platform.platformcorebackend.gameRegistry.port.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import java.util.List;

/**
 * Output port for persisting Game aggregates.
 */
public interface GameRegistryPort {
    Game save(Game game);
    List<Game> loadAll();
}