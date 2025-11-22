package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import java.util.UUID;

public record JoinLobbyByInviteCodeRequest(
        String inviteCode,
        UUID playerId
) {}
