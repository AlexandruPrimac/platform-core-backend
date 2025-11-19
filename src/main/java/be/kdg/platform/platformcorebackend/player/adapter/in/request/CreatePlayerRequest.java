package be.kdg.platform.platformcorebackend.player.adapter.in.request;

import java.util.UUID;

public record CreatePlayerRequest(
        UUID playerId,
        String name,
        String email,
        String avatarUrl,
        String bio
) { }