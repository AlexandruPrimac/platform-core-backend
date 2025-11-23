package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.adapter.in.LobbyController;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.GetLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetLobbyUseCaseImpl implements GetLobbyUseCase {

    private static final String CLASS_NAME = GetLobbyUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;

    @Override
    public Optional<Lobby> getLobby(LobbyId lobbyId) {
        log.debug("[{}] Loading lobby {}", CLASS_NAME, lobbyId.id());

        Optional<Lobby> lobby = loadLobbyPort.loadById(lobbyId.id());

        if (lobby.isPresent()) {
            log.debug("[{}] Successfully loaded lobby {}", CLASS_NAME, lobbyId.id());
        } else {
            log.warn("[{}] Lobby not found: {}", CLASS_NAME, lobbyId.id());
        }

        return lobby;
    }
}
