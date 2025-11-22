package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.CreateLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.CreateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {

    private static final String CLASS_NAME = CreateLobbyUseCaseImpl.class.getSimpleName();


    /**
     * Ports
     */
    private final CreateLobbyPort createLobbyPort;


    @Override
    public Lobby createLobby(GameId gameId, PlayerId playerId) {
        Lobby lobby = Lobby.createForGame(gameId, playerId);
        return createLobbyPort.create(lobby);
    }
}
