package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.security.SecureRandom;


import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Lobby {

    private UUID id;
    private UUID gameId;
    private UUID ownerPlayerId;
    private String inviteCode;
    private UUID opponentPlayerId;

    private LobbyMode mode;
    private LobbyStatus status;

    private Instant createdAt;
    private Instant updatedAt;

    public static Lobby createForGame(UUID gameId, UUID ownerPlayerId) {
        Instant now = Instant.now();
        String inviteCode = generateInviteCode();

        return new Lobby(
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

        this.opponentPlayerId = playerId;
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
