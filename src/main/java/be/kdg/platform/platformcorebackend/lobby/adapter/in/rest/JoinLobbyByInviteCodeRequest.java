package be.kdg.platform.platformcorebackend.lobby.adapter.in.rest;

import java.util.UUID;

public record JoinLobbyByInviteCodeRequest(
        String inviteCode,
        UUID playerId
) {}
