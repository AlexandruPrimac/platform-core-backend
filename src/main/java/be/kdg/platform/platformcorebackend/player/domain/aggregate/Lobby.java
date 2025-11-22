package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.player.core.lobby.CreateLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;


import java.time.Instant;
import java.util.UUID;

@Slf4j
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Lobby {

    private static final String CLASS_NAME = Lobby.class.getSimpleName();


    private UUID id;
    private GameId gameId;
    private PlayerId ownerPlayerId;
    private String inviteCode;
    private PlayerId opponentPlayerId;

    private LobbyMode mode;
    private LobbyStatus status;

    private Instant createdAt;
    private Instant updatedAt;

    public static Lobby createForGame(GameId gameId, PlayerId ownerPlayerId) {
        Instant now = Instant.now();
        String inviteCode = generateInviteCode();

        log.debug("[{}] Creating lobby for game {} by owner {}",
                CLASS_NAME, gameId.id(), ownerPlayerId.id());

        Lobby lobby = new Lobby(
                UUID.randomUUID(),
                gameId,
                ownerPlayerId,
                inviteCode,
                null,
                LobbyMode.UNDECIDED,
                LobbyStatus.OPEN,
                now,
                now
        );

        log.debug("[{}] Successfully created lobby {} for game {} with invite code {}",
                CLASS_NAME, lobby.getId(), gameId.id(), inviteCode);

        return lobby;
    }

    private static String generateInviteCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ023456789"; //no 1/I/0 to avoid confusion with L 0
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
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

//    public void joinMultiplayer(UUID opponentId) {
//        if (this.mode != LobbyMode.MULTIPLAYER) {
//            throw new IllegalStateException("Lobby is not in multiplayer mode");
//        }
//        if (this.status != LobbyStatus.WAITING_FOR_PLAYER) {
//            throw new IllegalStateException("Lobby is not waiting for a player");
//        }
//        this.opponentPlayerId = opponentId;
//        this.status = LobbyStatus.READY_TO_START;
//        touch();
//    }

    public void join(UUID playerId) {
        if (this.mode != LobbyMode.MULTIPLAYER) {
            throw new IllegalStateException("Cannot join a lobby that is not in MULTIPLAYER mode");
        }

        if (this.opponentPlayerId != null) {
            throw new IllegalStateException("Lobby already has two players");
        }

        if (playerId.equals(this.ownerPlayerId)) {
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


}
