package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.CreateLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.CreateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation responsible for creating new lobbies.
 *
 * <p>
 * This service:
 * <ul>
 *     <li>Creates a new {@link Lobby} aggregate for a given game and owner</li>
 *     <li>Delegates persistence to {@link CreateLobbyPort}</li>
 * </ul>
 *
 * <p>
 * The domain layer enforces all rules regarding valid lobby creation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {
    
    /**
     * Ports
     */
    private final CreateLobbyPort createLobbyPort;

    /**
     * Creates a new lobby for the specified game and owner.
     *
     * <p>
     * The lobby is constructed through the domain factory method
     * {@link Lobby#createForGame(GameId, PlayerId)} and then persisted
     * via the {@link CreateLobbyPort}.
     * </p>
     *
     * @param gameId   the ID of the game for which the lobby is being created
     * @param playerId the ID of the player who will own the lobby
     * @return the newly created {@link Lobby}
     */
    @Override
    public Lobby createLobby(GameId gameId, PlayerId playerId) {
        Lobby lobby = Lobby.createForGame(gameId, playerId);
        return createLobbyPort.create(lobby);
    }
}
