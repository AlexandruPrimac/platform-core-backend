package be.kdg.platform.platformcorebackend.player.adapater.in.response;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String username,
        String email
) { }