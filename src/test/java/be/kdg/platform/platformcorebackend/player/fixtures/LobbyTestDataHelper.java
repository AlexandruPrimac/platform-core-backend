package be.kdg.platform.platformcorebackend.player.fixtures;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.CreateLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Helper class for creating test data in integration tests.
 *
 * <p>
 * This class provides methods to create lobbies directly in the database
 * for integration testing purposes, bypassing domain logic when needed.
 * </p>
 */
@Component
@RequiredArgsConstructor
public class LobbyTestDataHelper {

    private final CreateLobbyPort createLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    /**
     * Creates a lobby in MULTIPLAYER mode, waiting for a player.
     *
     * @param gameId the game ID
     * @param ownerId the owner player ID
     * @return the created lobby
     */
    public Lobby createMultiplayerLobby(GameId gameId, PlayerId ownerId) {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                ownerId,
                generateInviteCode(),
                null, // no opponent yet
                LobbyMode.MULTIPLAYER,
                LobbyStatus.WAITING_FOR_PLAYER,
                Instant.now(),
                Instant.now()
        );
        return createLobbyPort.create(lobby);
    }

    /**
     * Creates a lobby in MULTIPLAYER mode with a specific invite code.
     *
     * @param gameId the game ID
     * @param ownerId the owner player ID
     * @param inviteCode the invite code
     * @return the created lobby
     */
    public Lobby createMultiplayerLobbyWithCode(GameId gameId, PlayerId ownerId, String inviteCode) {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                ownerId,
                inviteCode,
                null,
                LobbyMode.MULTIPLAYER,
                LobbyStatus.WAITING_FOR_PLAYER,
                Instant.now(),
                Instant.now()
        );
        return createLobbyPort.create(lobby);
    }

    /**
     * Creates a lobby in AI mode, ready to start.
     *
     * @param gameId the game ID
     * @param ownerId the owner player ID
     * @return the created lobby
     */
    public Lobby createAiLobby(GameId gameId, PlayerId ownerId) {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                ownerId,
                generateInviteCode(),
                null,
                LobbyMode.AI,
                LobbyStatus.READY_TO_START,
                Instant.now(),
                Instant.now()
        );
        return createLobbyPort.create(lobby);
    }

    /**
     * Creates a full lobby (owner + opponent).
     *
     * @param gameId the game ID
     * @param ownerId the owner player ID
     * @param opponentId the opponent player ID
     * @return the created lobby
     */
    public Lobby createFullLobby(GameId gameId, PlayerId ownerId, PlayerId opponentId) {
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                ownerId,
                generateInviteCode(),
                opponentId,
                LobbyMode.MULTIPLAYER,
                LobbyStatus.READY_TO_START,
                Instant.now(),
                Instant.now()
        );
        return createLobbyPort.create(lobby);
    }

    private String generateInviteCode() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }
}