package be.kdg.platform.platformcorebackend.player.port.in.player;

import java.util.UUID;

public record CreatePlayerCommand(
        UUID playerId,
        String displayName,
        String email,
        String profilePictureUrl,
        String bio
) {
}
