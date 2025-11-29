package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        PlayerInfoResponse playerInfoResponse
) { }