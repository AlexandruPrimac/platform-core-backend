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

/**
 * Use case implementation responsible for retrieving a lobby by its ID.
 *
 * <p>
 * This service:
 * <ul>
 *     <li>Loads a lobby using {@link LoadLobbyPort}</li>
 *     <li>Logs detailed information for debugging and traceability</li>
 *     <li>Returns the lobby wrapped in an {@link Optional}</li>
 * </ul>
 *
 * <p>
 * No domain rules are modified here; this use case simply fetches lobby state
 * and reports whether it exists.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetLobbyUseCaseImpl implements GetLobbyUseCase {

    private static final String CLASS_NAME = GetLobbyUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;

    /**
     * Retrieves a lobby by its identifier.
     *
     * <p>
     * Performs logging for visibility and delegates the actual loading to
     * {@link LoadLobbyPort}. If the lobby does not exist, an empty {@link Optional}
     * is returned.
     * </p>
     *
     * @param lobbyId the identifier of the lobby to retrieve
     * @return an {@link Optional} containing the lobby if found, otherwise empty
     */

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
