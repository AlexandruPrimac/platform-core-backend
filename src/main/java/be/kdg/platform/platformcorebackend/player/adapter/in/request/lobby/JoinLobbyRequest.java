package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import java.util.UUID;

public record JoinLobbyRequest(
        UUID playerId
) {}
