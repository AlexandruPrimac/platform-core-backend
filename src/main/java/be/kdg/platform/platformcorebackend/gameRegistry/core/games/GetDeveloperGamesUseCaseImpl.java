package be.kdg.platform.platformcorebackend.gameRegistry.core.games;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.GetDeveloperGamesUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of the {@link GetDeveloperGamesUseCase}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetDeveloperGamesUseCaseImpl implements GetDeveloperGamesUseCase {

    private static final String CLASS_NAME = GetDeveloperGamesUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadGameRegistryPort gameRegistryPort;

    /**
     * Retrieves all games registered by a specific developer.
     * <p>
     * This use case returns every {@link Game} associated with the given developer,
     * independent of the game's lifecycle status. The operation is read-only and
     * does not modify any state.
     *
     * @param developerUuid the unique identifier of the developer
     * @return a list of games registered by the specified developer
     */
    @Override
    @Transactional(readOnly = true)
    public List<Game> getGamesByDeveloper(UUID developerUuid) {
        DeveloperId developerId = new DeveloperId(developerUuid);
        log.debug("[{}] Fetching games for developer {}", CLASS_NAME, developerId.id());

        return gameRegistryPort.loadByDeveloperId(developerId);
    }
}