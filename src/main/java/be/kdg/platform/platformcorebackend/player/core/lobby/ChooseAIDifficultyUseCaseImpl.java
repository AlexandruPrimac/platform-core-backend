package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseAIDifficultyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for allowing the lobby owner to choose AI difficulty.
 *
 * <p>
 * This service:
 * <ul>
 *     <li>Loads the lobby using {@link LoadLobbyPort}</li>
 *     <li>Verifies that the requesting player is the lobby owner</li>
 *     <li>Applies the requested AI difficulty</li>
 *     <li>Persists the updated lobby via {@link UpdateLobbyPort}</li>
 * </ul>
 *
 * <p>
 * Only the lobby owner may change the AI difficulty. Domain logic for difficulty
 * changes is delegated to the {@link Lobby} aggregate.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChooseAIDifficultyUseCaseImpl implements ChooseAIDifficultyUseCase {

    private static final String CLASS_NAME = ChooseAIDifficultyUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    /**
     * Sets the AI difficulty for the specified lobby, if the requesting player is the owner.
     *
     * <p>
     * Steps performed:
     * <ul>
     *     <li>Loads the lobby by ID</li>
     *     <li>Validates that the player is the lobby owner</li>
     *     <li>Parses and applies the requested difficulty</li>
     *     <li>Saves the updated lobby state</li>
     * </ul>
     *
     * @param lobbyId        the ID of the lobby whose difficulty should be changed
     * @param playerId       the ID of the player making the request
     * @param difficultyName the name of the requested AI difficulty (e.g. "EASY", "MEDIUM", "HARD")
     * @return the updated {@link Lobby}
     * @throws IllegalArgumentException if the lobby does not exist or the difficulty is invalid
     * @throws IllegalStateException    if a non-owner attempts to change the difficulty
     */
    @Override
    public Lobby chooseDifficulty(LobbyId lobbyId, PlayerId playerId, String difficultyName) {
        log.debug("[{}] Player {} attempting to set AI difficulty to {} for lobby {}",
                CLASS_NAME, playerId.id(), difficultyName, lobbyId.id());

        Lobby lobby = loadLobbyPort.loadById(lobbyId.id())
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId.id()));

        if (!lobby.getOwnerPlayerId().equals(playerId)) {
            throw new IllegalStateException("Only the owner can choose the AI difficulty");
        }

        AIDifficulty difficulty = AIDifficulty.valueOf(difficultyName);
        lobby.chooseAIDifficulty(difficulty);

        Lobby updatedLobby = updateLobbyPort.update(lobby);

        log.info("[{}] AI difficulty set to {} for lobby {} by player {}",
                CLASS_NAME, difficulty, lobbyId.id(), playerId.id());

        return updatedLobby;
    }
}
