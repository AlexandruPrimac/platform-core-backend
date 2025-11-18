package be.kdg.platform.platformcorebackend.player.infrastructure.web.dto;

import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String username,
        String email
) { }