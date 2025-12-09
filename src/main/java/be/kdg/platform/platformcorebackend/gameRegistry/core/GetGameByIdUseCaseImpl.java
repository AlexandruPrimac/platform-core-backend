package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.EntityNotFoundException;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.GetGameByIdUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.GameRegistryPort;
import org.springframework.stereotype.Service;


@Service("registryGetGameByIdUseCase")
public class GetGameByIdUseCaseImpl implements GetGameByIdUseCase {

    private final GameRegistryPort gameRegistryPort;

    public GetGameByIdUseCaseImpl(GameRegistryPort gameRegistryPort) {
        this.gameRegistryPort = gameRegistryPort;
    }

    @Override
    public Game getGameById(GameId gameId) {
        return gameRegistryPort.loadById(gameId)
                .orElseThrow(() -> new EntityNotFoundException("Game not found with id: " + gameId.id()));
    }
}