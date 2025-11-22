package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import java.util.UUID;

public record CreateLobbyRequest(
        UUID gameId,
        UUID playerId
) {}
