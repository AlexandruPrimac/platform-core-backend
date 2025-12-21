package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

/**
 * Request DTO for join lobby by invite code operations.
 */
public record JoinLobbyByInviteCodeRequest(
        String inviteCode
) {
}
