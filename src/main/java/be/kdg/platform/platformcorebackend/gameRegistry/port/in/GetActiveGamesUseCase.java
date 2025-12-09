package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import java.util.List;

public interface GetActiveGamesUseCase {
    List<Game> getActiveGames();
}