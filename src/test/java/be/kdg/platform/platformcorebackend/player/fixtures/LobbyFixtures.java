package be.kdg.platform.platformcorebackend.player.fixtures;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.fixtures.builders.LobbyFixtureBuilder;

import java.util.UUID;

/**
 * Fixture factory for creating {@link Lobby} test data.
 *
 * <p>
 * Provides pre-configured builder instances for common lobby scenarios:
 * <ul>
 *     <li>Default lobbies with random but valid data</li>
 *     <li>Lobbies in specific states (OPEN, WAITING_FOR_PLAYER, READY_TO_START)</li>
 *     <li>Lobbies with specific modes (AI, MULTIPLAYER)</li>
 *     <li>Lobbies with or without opponents</li>
 * </ul>
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 * <pre>{@code
 * Lobby lobby = LobbyFixtures.builder()
 *     .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
 *     .withMode(LobbyMode.MULTIPLAYER)
 *     .build();
 * }</pre>
 */
public class LobbyFixtures {

    /**
     * Creates a new builder for generating Lobby fixtures.
     *
     * <p>
     * The builder is pre-configured with sensible defaults:
     * <ul>
     *     <li>Random UUID-based IDs</li>
     *     <li>Status: OPEN</li>
     *     <li>Mode: UNDECIDED</li>
     *     <li>No opponent</li>
     *     <li>Generated invite code</li>
     * </ul>
     * </p>
     *
     * @return a new {@link LobbyFixtureBuilder} instance
     */
    public static LobbyFixtureBuilder builder() {
        return new LobbyFixtureBuilder();
    }

    /**
     * Creates a default lobby with random data in OPEN status.
     *
     * @return a {@link Lobby} instance with default fixture values
     */
    public static Lobby defaultLobby() {
        return builder().build();
    }

    /**
     * Creates a lobby in OPEN status (newly created, mode not chosen yet).
     *
     * @return a {@link Lobby} in OPEN status
     */
    public static Lobby openLobby() {
        return builder()
                .withStatus(LobbyStatus.OPEN)
                .withMode(LobbyMode.UNDECIDED)
                .withOpponent(null)
                .build();
    }

    /**
     * Creates a lobby in WAITING_FOR_PLAYER status (multiplayer mode, no opponent yet).
     *
     * @return a {@link Lobby} waiting for an opponent
     */
    public static Lobby waitingForPlayerLobby() {
        return builder()
                .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
                .withMode(LobbyMode.MULTIPLAYER)
                .withOpponent(null)
                .build();
    }

    /**
     * Creates a lobby in READY_TO_START status with both owner and opponent.
     *
     * @return a {@link Lobby} ready to start
     */
    public static Lobby readyToStartLobby() {
        return builder()
                .withStatus(LobbyStatus.READY_TO_START)
                .withMode(LobbyMode.MULTIPLAYER)
                .withOpponent(new PlayerId(UUID.randomUUID()))
                .build();
    }

    /**
     * Creates a lobby configured for AI mode and ready to start.
     *
     * @return a {@link Lobby} in AI mode
     */
    public static Lobby aiLobby() {
        return builder()
                .withMode(LobbyMode.AI)
                .withStatus(LobbyStatus.READY_TO_START)
                .withOpponent(null)
                .build();
    }

    /**
     * Creates a lobby configured for multiplayer mode and waiting for a player.
     *
     * @return a {@link Lobby} in multiplayer mode
     */
    public static Lobby multiplayerLobby() {
        return builder()
                .withMode(LobbyMode.MULTIPLAYER)
                .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
                .build();
    }

    /**
     * Creates a lobby with a specific owner.
     *
     * @param ownerId the player ID of the lobby owner
     * @return a {@link Lobby} owned by the specified player
     */
    public static Lobby lobbyWithOwner(PlayerId ownerId) {
        return builder()
                .withOwner(ownerId)
                .build();
    }

    /**
     * Creates a lobby with both owner and opponent.
     *
     * @param ownerId the player ID of the lobby owner
     * @param opponentId the player ID of the opponent
     * @return a {@link Lobby} with both players
     */
    public static Lobby lobbyWithPlayers(PlayerId ownerId, PlayerId opponentId) {
        return builder()
                .withOwner(ownerId)
                .withOpponent(opponentId)
                .withStatus(LobbyStatus.READY_TO_START)
                .withMode(LobbyMode.MULTIPLAYER)
                .build();
    }

    /**
     * Creates a cancelled lobby.
     *
     * @return a {@link Lobby} in CANCELLED status
     */
    public static Lobby cancelledLobby() {
        return builder()
                .withStatus(LobbyStatus.CANCELLED)
                .build();
    }

    /**
     * Creates a lobby that has been started.
     *
     * @return a {@link Lobby} in STARTED status
     */
    public static Lobby startedLobby() {
        return builder()
                .withStatus(LobbyStatus.STARTED)
                .withMode(LobbyMode.MULTIPLAYER)
                .withOpponent(new PlayerId(UUID.randomUUID()))
                .build();
    }
}