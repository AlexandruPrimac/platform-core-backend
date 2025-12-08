package be.kdg.platform.platformcorebackend.gameRegistry.port.out;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;

import java.util.List;
import java.util.Optional;

public interface GameRegistryPort {
    Game save(Game game);
    List<Game> loadAll();

    Optional<Game> loadById(GameId id);
    List<Game> loadByDeveloperId(DeveloperId developerId);
    List<Game> loadAllActiveGames();
}