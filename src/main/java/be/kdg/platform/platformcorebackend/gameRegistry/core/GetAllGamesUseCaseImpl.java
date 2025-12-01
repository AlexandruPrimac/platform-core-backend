package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.GetAllGamesUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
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

    public static final String CLASS_NAME = GetAllGamesUseCaseImpl.class.getName();

    private final GameRegistryPort gameRegistryPort;

    @Override
    @Transactional(readOnly = true)
    public List<Game> getAllGames() {
        log.debug("[{}] Fetching all registered games", CLASS_NAME);
        return gameRegistryPort.loadAll();
    }
}