package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.GetActiveGamesUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetActiveGamesUseCaseImpl implements GetActiveGamesUseCase {
    private final GameRegistryPort gameRegistryPort;

    @Override
    public List<Game> getActiveGames() {
        // Calls the new Adapter method we created earlier
        return gameRegistryPort.loadAllActiveGames();
    }
}