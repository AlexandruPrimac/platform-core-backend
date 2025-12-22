package be.kdg.platform.platformcorebackend.player.fixtures.builders;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.instancio.Instancio;

import java.time.Instant;
import java.util.UUID;

import static org.instancio.Select.field;

/**
 * Builder for creating {@link Lobby} test fixtures using Instancio.
 *
 * <p>
 * This builder provides a fluent API for configuring lobby instances
 * with specific test data while using Instancio to generate reasonable
 * defaults for unspecified fields.
 * </p>
 *
 * <p>
 * Example usage:
 * </p>
 * <pre>{@code
 * Lobby lobby = new LobbyFixtureBuilder()
 *     .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
 *     .withMode(LobbyMode.MULTIPLAYER)
 *     .withOwner(ownerId)
 *     .build();
 * }</pre>
 */
public class LobbyFixtureBuilder {

    private LobbyId lobbyId;
    private GameId gameId;
    private PlayerId ownerId;
    private PlayerId opponentId;
    private LobbyStatus status;
    private LobbyMode mode;
    private String inviteCode;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Constructs a new builder with default values.
     */
    public LobbyFixtureBuilder() {
        // Initialize with defaults using proper constructors
        this.lobbyId = new LobbyId(UUID.randomUUID());
        this.gameId = new GameId(UUID.randomUUID());
        this.ownerId = new PlayerId(UUID.randomUUID());
        this.opponentId = null;
        this.status = LobbyStatus.OPEN;
        this.mode = LobbyMode.UNDECIDED;
        this.inviteCode = generateInviteCode();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    /**
     * Sets the lobby ID.
     *
     * @param lobbyId the unique identifier for the lobby
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withLobbyId(LobbyId lobbyId) {
        this.lobbyId = lobbyId;
        return this;
    }

    /**
     * Sets the game ID.
     *
     * @param gameId the unique identifier for the game
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withGameId(GameId gameId) {
        this.gameId = gameId;
        return this;
    }

    /**
     * Sets the lobby owner.
     *
     * @param ownerId the unique identifier of the lobby owner
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withOwner(PlayerId ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    /**
     * Sets the opponent player.
     *
     * @param opponentId the unique identifier of the opponent (null if no opponent)
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withOpponent(PlayerId opponentId) {
        this.opponentId = opponentId;
        return this;
    }

    /**
     * Sets the lobby status.
     *
     * @param status the current status of the lobby
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withStatus(LobbyStatus status) {
        this.status = status;
        return this;
    }

    /**
     * Sets the lobby mode.
     *
     * @param mode the game mode (AI, MULTIPLAYER, or UNDECIDED)
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withMode(LobbyMode mode) {
        this.mode = mode;
        return this;
    }

    /**
     * Sets the invite code.
     *
     * @param inviteCode the unique invite code for the lobby
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
        return this;
    }

    /**
     * Sets the creation timestamp.
     *
     * @param createdAt the instant when the lobby was created
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    /**
     * Sets the last update timestamp.
     *
     * @param updatedAt the instant when the lobby was last updated
     * @return this builder instance for method chaining
     */
    public LobbyFixtureBuilder withUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    /**
     * Builds a {@link Lobby} instance using Instancio with the configured values.
     *
     * <p>
     * This method uses reflection and Instancio to construct the lobby,
     * bypassing any domain constructors that might have validation logic.
     * </p>
     *
     * @return a fully configured {@link Lobby} instance for testing
     */
    public Lobby build() {
        return Instancio.of(Lobby.class)
                .set(field("id"), lobbyId)
                .set(field("gameId"), gameId)
                .set(field("ownerPlayerId"), ownerId)
                .set(field("opponentPlayerId"), opponentId)
                .set(field("status"), status)
                .set(field("mode"), mode)
                .set(field("inviteCode"), inviteCode)
                .set(field("createdAt"), createdAt)
                .set(field("updatedAt"), updatedAt)
                .create();
    }

    /**
     * Generates a random 6-character invite code.
     *
     * @return a random invite code in uppercase
     */
    private String generateInviteCode() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }
}