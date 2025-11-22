package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;

import java.util.UUID;

public record ChooseModeRequest(
        LobbyMode mode,
        UUID playerId
) {}