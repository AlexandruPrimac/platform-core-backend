package be.kdg.platform.platformcorebackend.lobby.adapter.in.rest;

import java.util.UUID;

public record CreateLobbyRequest(
        UUID gameId,
        UUID playerId
) {}
