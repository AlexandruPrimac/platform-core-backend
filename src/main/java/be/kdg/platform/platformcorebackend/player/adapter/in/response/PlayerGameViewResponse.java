package be.kdg.platform.platformcorebackend.player.adapter.in.response;


import java.time.Instant;
import java.util.UUID;

public record PlayerGameViewResponse(
        UUID gameId,
        String name,
        String description,
        String iconUrl,
        boolean favourite,
        Instant purchasedAt,
        Boolean externalAcl
) { }