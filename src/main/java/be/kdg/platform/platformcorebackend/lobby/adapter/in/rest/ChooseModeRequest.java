package be.kdg.platform.platformcorebackend.lobby.adapter.in.rest;

import be.kdg.platform.platformcorebackend.lobby.domain.enums.LobbyMode;

import java.util.UUID;

public record ChooseModeRequest(
        LobbyMode mode,
        UUID playerId
) {}