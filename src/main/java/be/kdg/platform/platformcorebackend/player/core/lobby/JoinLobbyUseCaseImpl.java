package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation responsible for allowing players to join lobbies.
 *
 * <p>
 * This service:
 * <ul>
 *     <li>Loads a lobby by ID or invite code using {@link LoadLobbyPort}</li>
 *     <li>Validates that the lobby exists</li>
 *     <li>Delegates join logic to the {@link Lobby} aggregate</li>
 *     <li>Persists updated lobby state through {@link UpdateLobbyPort}</li>
 * </ul>
 *
 * <p>
 * The {@link Lobby} aggregate enforces all business rules for joining,
 * such as capacity limits, duplicate joins, and invite-based access.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class JoinLobbyUseCaseImpl implements JoinLobbyUseCase {

    private static final String CLASS_NAME = JoinLobbyUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    /**
     * Allows a player to join a lobby using the lobby's ID.
     *
     * <p>
     * The method loads the lobby, verifies its existence, invokes
     * {@link Lobby#join}, and then persists the updated state.
     * </p>
     *
     * @param lobbyId  the ID of the lobby to join
     * @param playerId the ID of the player attempting to join
     * @return the updated {@link Lobby}
     * @throws IllegalArgumentException if the lobby does not exist
     */
    @Override
    public Lobby joinLobby(LobbyId lobbyId, PlayerId playerId) {
        log.debug("[{}] Player {} attempting to join lobby {}", CLASS_NAME, playerId.id(), lobbyId.id());

        Lobby lobby = loadLobbyPort.loadById(lobbyId.id())
                .orElseThrow(() -> {
                    log.warn("[{}] Lobby not found: {}", CLASS_NAME, lobbyId.id());
                    return new IllegalArgumentException("Lobby not found: " + lobbyId.id());
                });

        lobby.join(playerId.id());

        log.debug("[{}] Player {} successfully joined lobby {}", CLASS_NAME, playerId.id(), lobbyId.id());

        return updateLobbyPort.update(lobby);
    }

    /**
     * Allows a player to join a lobby using a unique invite code.
     *
     * <p>
     * The method loads the lobby via {@link LoadLobbyPort#loadByInviteCode(String)},
     * delegates joining to the domain model, and persists the updated state.
     * </p>
     *
     * @param inviteCode the invite code that identifies the lobby
     * @param playerId   the ID of the player attempting to join
     * @return the updated {@link Lobby}
     * @throws IllegalArgumentException if no lobby matches the invite code
     */
    @Override
    public Lobby joinLobbyByInviteCode(String inviteCode, PlayerId playerId) {
        log.debug("[{}] Player {} attempting to join lobby via invite code '{}'", CLASS_NAME, playerId.id(), inviteCode);

        Lobby lobby = loadLobbyPort.loadByInviteCode(inviteCode)
                .orElseThrow(() -> {
                    log.warn("[{}] Lobby not found for invite code '{}'", CLASS_NAME, inviteCode);
                    return new IllegalArgumentException("Lobby not found for invite code: " + inviteCode);
                });

        lobby.join(playerId.id());

        log.debug("[{}] Player {} successfully joined lobby {} via invite code '{}'", CLASS_NAME, playerId.id(), lobby.getId().id(), inviteCode);

        return updateLobbyPort.update(lobby);
    }
}
