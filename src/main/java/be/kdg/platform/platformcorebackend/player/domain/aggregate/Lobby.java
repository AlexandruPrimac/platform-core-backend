package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain class for lobby.
 * <p>
 * Manages players gathering before a game starts
 * <p>
 * Has its own lifecycle independent from GameSession
 * <p>
 * Controls membership and lobby state
 */
@Slf4j
@Getter
public class Lobby {


    private static final String CLASS_NAME = Lobby.class.getSimpleName();

    private final LobbyId id;
    private final GameId gameId;
    private final PlayerId ownerPlayerId;
    private final String inviteCode;
    private PlayerId opponentPlayerId;
    private AIDifficulty aidifficulty;
    private LobbyMode mode;
    private LobbyStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public static Lobby createForGame(GameId gameId, PlayerId ownerPlayerId) {
        Instant now = Instant.now();
        String inviteCode = generateInviteCode();

        log.debug("[{}] Creating lobby for game {} by owner {}",
                CLASS_NAME, gameId.id(), ownerPlayerId.id());

        Lobby lobby = new Lobby(
                LobbyId.create(),
                gameId,
                ownerPlayerId,
                inviteCode,
                null,
                AIDifficulty.NON,
                LobbyMode.UNDECIDED,
                LobbyStatus.OPEN,
                now,
                now
        );

        log.debug("[{}] Successfully created lobby {} for game {} with invite code {}",
                CLASS_NAME, lobby.getId().id(), gameId.id(), inviteCode);

        return lobby;
    }

    public Lobby(
            LobbyId id,
            GameId gameId,
            PlayerId ownerPlayerId,
            String inviteCode,
            PlayerId opponentPlayerId,
            AIDifficulty aiDifficulty,
            LobbyMode mode,
            LobbyStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.gameId = gameId;
        this.ownerPlayerId = ownerPlayerId;
        this.inviteCode = inviteCode;
        this.opponentPlayerId = opponentPlayerId;
        this.aidifficulty = aiDifficulty;
        this.mode = mode;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void chooseAiMode() {
        this.mode = LobbyMode.AI;
        this.status = LobbyStatus.READY_TO_START;
        touch();
    }

    public void chooseMultiplayerMode() {
        this.mode = LobbyMode.MULTIPLAYER;
        this.status = LobbyStatus.WAITING_FOR_PLAYER;
        touch();
    }

    public void chooseAIDifficulty(AIDifficulty aidifficulty) {
        this.aidifficulty = aidifficulty;
        touch();
    }

    public void join(UUID playerId) {
        if (this.mode != LobbyMode.MULTIPLAYER) {
            throw new IllegalStateException("Cannot join a lobby that is not in MULTIPLAYER mode");
        }

        if (this.opponentPlayerId != null) {
            throw new IllegalStateException("Lobby already has two players");
        }

        if (playerId.equals(this.ownerPlayerId.id())) {
            throw new IllegalArgumentException("Owner cannot join the lobby as opponent");
        }

        this.opponentPlayerId = new PlayerId(playerId);
        this.status = LobbyStatus.READY_TO_START;
        touch();
    }

    public void cancel() {
        this.status = LobbyStatus.CANCELLED;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    /**
     * Helper Functions
     */

    private static String generateInviteCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ023456789"; // avoids 1/I/0 confusion
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
