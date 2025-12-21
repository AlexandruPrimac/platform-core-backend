package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseLobbyModeUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation responsible for allowing the lobby owner
 * to choose or change the mode of an existing lobby.
 *
 * <p>
 * This service:
 * <ul>
 *     <li>Loads the lobby using {@link LoadLobbyPort}</li>
 *     <li>Verifies that the requesting player is the lobby owner</li>
 *     <li>Applies the requested lobby mode (AI or MULTIPLAYER)</li>
 *     <li>Persists the updated lobby via {@link UpdateLobbyPort}</li>
 * </ul>
 *
 * <p>
 * Only the lobby owner may change the mode. Domain logic for mode switching
 * is delegated to the {@link Lobby} aggregate.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class ChooseLobbyModeUseCaseImpl implements ChooseLobbyModeUseCase {

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    /**
     * Changes the mode of the specified lobby, if the requesting player is the owner.
     *
     * <p>
     * Steps performed:
     * <ul>
     *     <li>Loads the lobby by ID</li>
     *     <li>Validates that the player is the lobby owner</li>
     *     <li>Parses and applies the requested mode</li>
     *     <li>Saves the updated lobby state</li>
     * </ul>
     *
     * @param lobbyId  the ID of the lobby whose mode should be changed
     * @param playerId the ID of the player making the request
     * @param modeName the name of the requested lobby mode (e.g. "AI", "MULTIPLAYER")
     * @return the updated {@link Lobby}
     * @throws IllegalArgumentException if the lobby does not exist or the mode is invalid
     * @throws IllegalStateException if a non-owner attempts to change the lobby mode
     */
    @Override
    public Lobby chooseMode(LobbyId lobbyId, PlayerId playerId, String modeName) {

        Lobby lobby = loadLobbyPort.loadById(lobbyId.id())
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId.id()));

        if (!lobby.getOwnerPlayerId().equals(playerId)) {
            throw new IllegalStateException("Only the owner can choose the mode");
        }

        LobbyMode mode = LobbyMode.valueOf(modeName);

        switch (mode) {
            case AI -> lobby.chooseAiMode();
            case MULTIPLAYER -> lobby.chooseMultiplayerMode();
            default -> throw new IllegalArgumentException("Unsupported mode: " + modeName);
        }

        return updateLobbyPort.update(lobby);
    }
}
