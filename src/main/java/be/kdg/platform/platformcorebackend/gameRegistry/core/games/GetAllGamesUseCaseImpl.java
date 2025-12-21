package be.kdg.platform.platformcorebackend.gameRegistry.core.games;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.GetAllGamesUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of GetAllGamesUseCase.
 */
@Slf4j
@Service("gameRegistryGetAllGamesUseCase")
@RequiredArgsConstructor
public class GetAllGamesUseCaseImpl implements GetAllGamesUseCase {

    private static final String CLASS_NAME = GetAllGamesUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadGameRegistryPort gameRegistryPort;

    /**
     * Retrieves all games registered on the platform.
     * <p>
     * This use case returns every {@link Game} currently stored in the game registry,
     * regardless of their lifecycle status. The operation is read-only and does not
     * modify any state.
     *
     * @return a list of all registered games
     */
    @Override
    @Transactional(readOnly = true)
    public List<Game> getAllGames() {
        log.debug("[{}] Fetching all registered games", CLASS_NAME);
        return gameRegistryPort.loadAll();
    }
}