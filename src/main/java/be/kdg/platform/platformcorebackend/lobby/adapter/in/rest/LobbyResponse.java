package be.kdg.platform.platformcorebackend.lobby.adapter.in.rest;

import be.kdg.platform.platformcorebackend.lobby.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.lobby.domain.enums.LobbyStatus;

import java.util.UUID;

public record LobbyResponse(
        UUID id,
        String inviteCode,
        UUID gameId,
        UUID ownerPlayerId,
        UUID opponentPlayerId,
        LobbyMode mode,
        LobbyStatus status
) {}
