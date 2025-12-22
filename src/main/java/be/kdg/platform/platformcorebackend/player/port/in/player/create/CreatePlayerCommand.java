package be.kdg.platform.platformcorebackend.player.port.in.player.create;

import java.util.UUID;
/**
 * Command for create player operations.
 */

public record CreatePlayerCommand(
        UUID playerId,
        String displayName,
        String email,
        String profilePictureUrl,
        String bio
) {
}
